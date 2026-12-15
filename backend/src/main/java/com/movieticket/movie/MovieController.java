package com.movieticket.movie;

import com.movieticket.common.ApiResponse;
import com.movieticket.common.PageResponse;
import com.movieticket.movie.dto.MovieDetailResponse;
import com.movieticket.movie.dto.MovieResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ApiResponse<PageResponse<MovieResponse>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) MovieStatus status
    ) {
        return ApiResponse.ok(movieService.list(keyword, genre, status, page, pageSize));
    }

    @GetMapping("/genres")
    public ApiResponse<List<String>> genres() {
        return ApiResponse.ok(movieService.listGenres());
    }

    @GetMapping("/{id}")
    public ApiResponse<MovieDetailResponse> detail(@PathVariable Long id) {
        return ApiResponse.ok(movieService.detail(id));
    }
}
