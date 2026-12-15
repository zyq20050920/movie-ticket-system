package com.movieticket.user.dto;

import com.movieticket.user.Role;
import com.movieticket.user.User;
import com.movieticket.user.UserStatus;
import java.time.LocalDateTime;

public record UserAdminResponse(
        Long id,
        String username,
        String nickname,
        Role role,
        UserStatus status,
        LocalDateTime createdAt
) {

    public static UserAdminResponse from(User user) {
        return new UserAdminResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
