package com.movieticket.movie.dto;

import com.movieticket.movie.MovieStatus;
import jakarta.validation.constraints.NotNull;

public record MovieStatusRequest(
        @NotNull(message = "上映状态不能为空")
        MovieStatus status
) {
}
