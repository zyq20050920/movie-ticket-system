package com.movieticket.admin;

import com.movieticket.admin.dto.AdminStatsResponse;
import com.movieticket.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final AdminStatsService adminStatsService;

    public AdminStatsController(AdminStatsService adminStatsService) {
        this.adminStatsService = adminStatsService;
    }

    @GetMapping
    public ApiResponse<AdminStatsResponse> stats() {
        return ApiResponse.ok(adminStatsService.getStats());
    }
}
