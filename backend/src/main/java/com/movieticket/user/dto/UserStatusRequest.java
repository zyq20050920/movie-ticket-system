package com.movieticket.user.dto;

import com.movieticket.user.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusRequest(
        @NotNull(message = "用户状态不能为空")
        UserStatus status
) {
}
