package com.movieticket.user;

import com.movieticket.common.PageResponse;
import com.movieticket.common.PageValidator;
import com.movieticket.common.exception.ApiException;
import com.movieticket.user.dto.UserAdminResponse;
import com.movieticket.user.dto.UserStatusRequest;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserAdminService {

    private final UserRepository userRepository;

    public UserAdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserAdminResponse> list(
            String keyword,
            Role role,
            UserStatus status,
            int page,
            int pageSize
    ) {
        PageValidator.validate(page, pageSize);
        String normalizedKeyword = normalizeKeyword(keyword);
        Specification<User> specification = (root, query, cb) -> cb.conjunction();
        if (role != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("role"), role));
        }
        if (status != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }
        if (normalizedKeyword != null) {
            String pattern = likePattern(normalizedKeyword.toLowerCase(Locale.ROOT));
            specification = specification.and((root, query, cb) -> cb.or(
                    cb.like(cb.lower(root.<String>get("username")), pattern, '\\'),
                    cb.like(cb.lower(root.<String>get("nickname")), pattern, '\\')
            ));
        }

        Pageable pageable = PageRequest.of(
                page - 1,
                pageSize,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))
        );
        Page<User> users = userRepository.findAll(specification, pageable);
        return PageResponse.of(users.map(UserAdminResponse::from));
    }

    @Transactional
    public UserAdminResponse updateStatus(
            String operatorUsername,
            Long id,
            UserStatusRequest request
    ) {
        User operator = userRepository.findByUsername(operatorUsername)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "登录用户不存在"));
        User target = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "用户不存在"));

        if (operator.getId().equals(target.getId()) || target.getRole() == Role.ADMIN) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "不能修改当前登录账号或管理员账号的状态"
            );
        }

        target.changeStatus(request.status());
        User saved = userRepository.saveAndFlush(target);
        return UserAdminResponse.from(saved);
    }

    private String normalizeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return null;
        }
        String trimmed = keyword.trim();
        if (trimmed.length() > 50) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "搜索关键字不能超过 50 个字符");
        }
        return trimmed;
    }

    private String likePattern(String value) {
        String escaped = value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
