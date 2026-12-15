package com.movieticket.order.dto;

import com.movieticket.order.SeatStatus;

public record SeatStateResponse(
        Integer rowNo,
        Integer colNo,
        SeatStatus status
) {
}
