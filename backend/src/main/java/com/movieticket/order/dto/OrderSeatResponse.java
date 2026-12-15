package com.movieticket.order.dto;

import com.movieticket.order.OrderSeat;
import java.math.BigDecimal;

public record OrderSeatResponse(
        Integer rowNo,
        Integer colNo,
        BigDecimal price
) {

    public static OrderSeatResponse from(OrderSeat seat) {
        return new OrderSeatResponse(seat.getRowNo(), seat.getColNo(), seat.getPrice());
    }
}
