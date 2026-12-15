package com.movieticket.showtime.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowtimeRequest(
        @NotNull(message = "电影不能为空")
        Long movieId,

        @NotNull(message = "影厅不能为空")
        Long hallId,

        @NotNull(message = "开始时间不能为空")
        LocalDateTime startTime,

        @NotNull(message = "结束时间不能为空")
        LocalDateTime endTime,

        @NotNull(message = "票价不能为空")
        @DecimalMin(value = "0.01", message = "票价必须大于 0")
        @Digits(integer = 6, fraction = 2, message = "票价最多保留 2 位小数")
        BigDecimal price
) {
}
