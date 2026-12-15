package com.movieticket.showtime.dto;

import com.movieticket.hall.HallType;
import com.movieticket.showtime.Showtime;
import com.movieticket.showtime.ShowtimeStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeResponse(
        Long id,
        Long hallId,
        String hallName,
        HallType hallType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price,
        ShowtimeStatus status
) {

    public static ShowtimeResponse from(Showtime showtime) {
        return new ShowtimeResponse(
                showtime.getId(),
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
