package com.movieticket.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "账号不能为空")
        @Size(max = 50, message = "账号长度不能超过 50 位")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(max = 100, message = "密码长度不正确")
        String password
) {
}
