package com.movieticket.admin.dto;

import java.math.BigDecimal;

public record MovieBoxOfficeResponse(
        Long movieId,
        String movieTitle,
        long orderCount,
        long ticketCount,
        BigDecimal revenue
) {
}
