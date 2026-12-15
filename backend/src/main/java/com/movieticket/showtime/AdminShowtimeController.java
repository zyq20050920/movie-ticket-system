package com.movieticket.showtime;

import com.movieticket.common.ApiResponse;
import com.movieticket.common.PageResponse;
import com.movieticket.showtime.dto.AdminShowtimeResponse;
import com.movieticket.showtime.dto.ShowtimeRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/showtimes")
public class AdminShowtimeController {

    private final ShowtimeService showtimeService;

    public AdminShowtimeController(ShowtimeService showtimeService) {
        this.showtimeService = showtimeService;
    }

    @GetMapping
    public ApiResponse<PageResponse<AdminShowtimeResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.ok(showtimeService.list(page, pageSize));
    }

    @PostMapping
    public ApiResponse<AdminShowtimeResponse> create(@Valid @RequestBody ShowtimeRequest request) {
        return ApiResponse.ok(showtimeService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AdminShowtimeResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ShowtimeRequest request
    ) {
        return ApiResponse.ok(showtimeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        showtimeService.delete(id);
        return ApiResponse.ok(null);
    }
}
