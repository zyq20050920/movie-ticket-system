package com.movieticket.auth;

import com.movieticket.auth.dto.LoginRequest;
import com.movieticket.auth.dto.LoginResponse;
import com.movieticket.auth.dto.RegisterRequest;
import com.movieticket.auth.dto.UserResponse;
import com.movieticket.common.exception.ApiException;
import com.movieticket.security.JwtService;
import com.movieticket.user.Role;
import com.movieticket.user.User;
import com.movieticket.user.UserRepository;
import com.movieticket.user.UserStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final String DUPLICATE_USERNAME_MESSAGE = "账号已存在，请更换其他账号";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "两次输入的密码不一致");
        }

        String username = request.username().trim();
        String nickname = request.nickname().trim();
        if (nickname.length() < 2 || nickname.length() > 20) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "昵称长度需为 2-20 个字符");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, DUPLICATE_USERNAME_MESSAGE);
        }

        User user = new User(
                username,
                nickname,
                passwordEncoder.encode(request.password()),
                Role.USER,
                UserStatus.ACTIVE
        );

        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, DUPLICATE_USERNAME_MESSAGE);
        }

        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "账号或密码错误"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "账号已被禁用，请联系管理员");
        }

        String token = jwtService.generateToken(user);
        return new LoginResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name()
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "登录用户不存在或已失效"));
        return UserResponse.from(user);
    }
}
