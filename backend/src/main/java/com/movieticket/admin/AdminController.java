package com.movieticket.admin;

import com.movieticket.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员访问预留接口，用于验证 ADMIN 角色权限；不包含具体业务。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/ping")
    public ApiResponse<AdminAccessResponse> ping() {
        return ApiResponse.ok(new AdminAccessResponse("ADMIN", "管理员权限校验通过"));
    }

    public record AdminAccessResponse(String scope, String message) {
    }
}
