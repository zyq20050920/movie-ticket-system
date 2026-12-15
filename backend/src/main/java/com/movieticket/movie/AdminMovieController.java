package com.movieticket.movie;

import com.movieticket.common.ApiResponse;
import com.movieticket.common.PageResponse;
import com.movieticket.movie.dto.MovieRequest;
import com.movieticket.movie.dto.MovieResponse;
import com.movieticket.movie.dto.MovieStatusRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/movies")
public class AdminMovieController {

    private final MovieService movieService;

    public AdminMovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ApiResponse<PageResponse<MovieResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) MovieStatus status
    ) {
        return ApiResponse.ok(movieService.list(keyword, genre, status, page, pageSize));
    }

    @PostMapping
    public ApiResponse<MovieResponse> create(@Valid @RequestBody MovieRequest request) {
        return ApiResponse.ok(movieService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<MovieResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody MovieRequest request
    ) {
        return ApiResponse.ok(movieService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<MovieResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody MovieStatusRequest request
    ) {
        return ApiResponse.ok(movieService.updateStatus(id, request));
    }
}
