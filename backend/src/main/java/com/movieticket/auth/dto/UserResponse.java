package com.movieticket.auth.dto;

import com.movieticket.user.User;

public record UserResponse(
        Long userId,
        String username,
        String nickname,
        String role,
        String status
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getRole().name(),
                user.getStatus().name()
        );
    }
}
