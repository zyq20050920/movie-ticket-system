package com.movieticket.movie.dto;

import com.movieticket.movie.MovieStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record MovieRequest(
        @NotBlank(message = "片名不能为空")
        @Size(max = 100, message = "片名长度不能超过 100 个字符")
        String title,

        @NotBlank(message = "导演不能为空")
        @Size(max = 100, message = "导演长度不能超过 100 个字符")
        String director,

        @NotBlank(message = "主演不能为空")
        @Size(max = 500, message = "主演长度不能超过 500 个字符")
        String actors,

        @NotBlank(message = "类型不能为空")
        @Size(max = 100, message = "类型长度不能超过 100 个字符")
        String genre,

        @NotNull(message = "时长不能为空")
        @Min(value = 1, message = "时长必须大于 0")
        @Max(value = 600, message = "时长不能超过 600 分钟")
        Integer durationMinutes,

        @NotNull(message = "评分不能为空")
        @DecimalMin(value = "0.0", message = "评分不能低于 0")
        @DecimalMax(value = "10.0", message = "评分不能高于 10")
        @Digits(integer = 2, fraction = 1, message = "评分最多保留 1 位小数")
        BigDecimal rating,

        @NotBlank(message = "海报地址不能为空")
        @Size(max = 500, message = "海报地址长度不能超过 500 个字符")
        String posterUrl,

        @NotBlank(message = "简介不能为空")
        @Size(max = 5000, message = "简介长度不能超过 5000 个字符")
        String description,

        @NotNull(message = "上映日期不能为空")
        LocalDate releaseDate,

        @NotNull(message = "上映状态不能为空")
        MovieStatus status
) {
}
