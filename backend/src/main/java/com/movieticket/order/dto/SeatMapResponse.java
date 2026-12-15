package com.movieticket.order.dto;

import com.movieticket.hall.HallType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SeatMapResponse(
        Long showtimeId,
        Long movieId,
        String movieTitle,
        String moviePosterUrl,
        Long hallId,
        String hallName,
        HallType hallType,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price,
        Integer rowCount,
        Integer columnCount,
        boolean saleOpen,
        List<SeatStateResponse> seats
) {
}
