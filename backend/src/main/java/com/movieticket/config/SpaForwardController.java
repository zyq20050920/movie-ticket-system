package com.movieticket.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前端使用 Vue Router history 模式，刷新页面时回退到 index.html。
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/",
            "/login",
            "/register",
            "/orders",
            "/admin",
            "/admin/**",
            "/movies/**",
            "/showtimes/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
