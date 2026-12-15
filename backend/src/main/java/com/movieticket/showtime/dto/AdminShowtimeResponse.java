package com.movieticket.showtime.dto;

import com.movieticket.hall.HallType;
import com.movieticket.showtime.Showtime;
import com.movieticket.showtime.ShowtimeStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminShowtimeResponse(
        Long id,
        Long movieId,
        String movieTitle,
        Long hallId,
        String hallName,
        HallType hallType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price,
        ShowtimeStatus status
) {

    public static AdminShowtimeResponse from(Showtime showtime) {
        return new AdminShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getId(),
                showtime.getMovie().getTitle(),
                showtime.getHall().getId(),
                showtime.getHall().getName(),
                showtime.getHall().getType(),
                showtime.getStartTime(),
                showtime.getEndTime(),
                showtime.getPrice(),
                showtime.getStatus()
        );
    }
}
