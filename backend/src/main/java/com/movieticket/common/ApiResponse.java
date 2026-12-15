package com.movieticket.common;

/**
 * 通用接口响应，后续业务接口可在此基础上扩展 data 字段。
 */
public record ApiResponse(int code, String message) {

    public static ApiResponse ok() {
        return new ApiResponse(0, "ok");
    }
}
