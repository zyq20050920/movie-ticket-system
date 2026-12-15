package com.movieticket.movie.dto;

import com.movieticket.movie.Movie;
import com.movieticket.movie.MovieStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovieResponse(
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
        MovieStatus status
) {

    public static MovieResponse from(Movie movie) {
        return new MovieResponse(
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
                movie.getStatus()
        );
    }
}
