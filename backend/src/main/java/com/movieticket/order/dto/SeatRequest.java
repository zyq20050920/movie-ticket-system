package com.movieticket.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SeatRequest(
        @NotNull(message = "座位行号不能为空")
        @Min(value = 1, message = "座位行号必须大于 0")
        Integer rowNo,

        @NotNull(message = "座位列号不能为空")
        @Min(value = 1, message = "座位列号必须大于 0")
        Integer colNo
) {
}
