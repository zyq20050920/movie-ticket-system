package com.movieticket.hall.dto;

import com.movieticket.hall.HallType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record HallRequest(
        @NotBlank(message = "影厅名不能为空")
        @Size(max = 50, message = "影厅名长度不能超过 50 个字符")
        String name,

        @NotNull(message = "影厅类型不能为空")
        HallType type,

        @NotNull(message = "座位行数不能为空")
        @Min(value = 1, message = "座位行数必须大于 0")
        @Max(value = 50, message = "座位行数不能超过 50")
        Integer rowCount,

        @NotNull(message = "座位列数不能为空")
        @Min(value = 1, message = "座位列数必须大于 0")
        @Max(value = 50, message = "座位列数不能超过 50")
        Integer columnCount
) {
}
