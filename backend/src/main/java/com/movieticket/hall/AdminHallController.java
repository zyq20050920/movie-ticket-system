package com.movieticket.hall;

import com.movieticket.common.ApiResponse;
import com.movieticket.common.PageResponse;
import com.movieticket.hall.dto.HallRequest;
import com.movieticket.hall.dto.HallResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/halls")
public class AdminHallController {

    private final HallService hallService;

    public AdminHallController(HallService hallService) {
        this.hallService = hallService;
    }

    @GetMapping
    public ApiResponse<PageResponse<HallResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(hallService.list(page, pageSize));
    }

    @PostMapping
    public ApiResponse<HallResponse> create(@Valid @RequestBody HallRequest request) {
        return ApiResponse.ok(hallService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<HallResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody HallRequest request
    ) {
        return ApiResponse.ok(hallService.update(id, request));
    }
}
