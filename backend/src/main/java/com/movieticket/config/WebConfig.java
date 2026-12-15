package com.movieticket.config;

import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 将前端构建目录作为 8080 端口下的静态资源来源，便于最终验收时统一访问。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebConfig.class);

    private final String frontendLocation;

    public WebConfig(@Value("${app.frontend-dist:../frontend/dist}") String frontendDist) {
        Path path = Path.of(frontendDist).toAbsolutePath().normalize();
        if (!Files.isDirectory(path)) {
            log.warn("前端构建目录不存在: {}，请先在 frontend/ 执行 npm run build", path);
        }
        String location = path.toUri().toString();
        this.frontendLocation = location.endsWith("/") ? location : location + "/";
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/assets/**")
                .addResourceLocations(frontendLocation + "assets/");
        registry.addResourceHandler("/posters/**")
                .addResourceLocations(frontendLocation + "posters/");
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(frontendLocation + "uploads/");
        registry.addResourceHandler(
                        "/index.html",
                        "/favicon.svg",
                        "/favicon.ico",
                        "/favicon.png"
                )
                .addResourceLocations(frontendLocation);
    }
}
