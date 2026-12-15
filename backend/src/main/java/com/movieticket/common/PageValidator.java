package com.movieticket.common;

import com.movieticket.common.exception.ApiException;
import org.springframework.http.HttpStatus;

public final class PageValidator {

    private PageValidator() {
    }

    public static void validate(int page, int pageSize) {
        if (page < 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "页码 page 必须大于等于 1");
        }
        if (pageSize < 1 || pageSize > 100) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "每页数量 pageSize 必须在 1-100 之间");
        }
    }
}
