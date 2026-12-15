package com.movieticket.movie.dto;

import com.movieticket.movie.Movie;
import com.movieticket.movie.MovieStatus;
import com.movieticket.showtime.dto.ShowtimeResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MovieDetailResponse(
        Long id,
        String title,
        String director,
        String actors,
        String genre,
        Integer durationMinutes,
        BigDecimal rating,
        String posterUrl,
        String description,
        LocalDate releaseDate,
        MovieStatus status,
        List<ShowtimeResponse> showtimes
) {

    public static MovieDetailResponse of(Movie movie, List<ShowtimeResponse> showtimes) {
        return new MovieDetailResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDirector(),
                movie.getActors(),
                movie.getGenre(),
                movie.getDurationMinutes(),
                movie.getRating(),
                movie.getPosterUrl(),
                movie.getDescription(),
                movie.getReleaseDate(),
                movie.getStatus(),
                showtimes
        );
    }
}
