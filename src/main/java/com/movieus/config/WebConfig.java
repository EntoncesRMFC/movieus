package com.movieus.config;

import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AdminInterceptor admin;
    private final Path uploads;

    public WebConfig(AdminInterceptor admin, @Value("${app.upload.path}") Path uploads) {
        this.admin = admin;
        this.uploads = uploads.toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String directory = uploads.toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(
            directory.endsWith("/") ? directory : directory + "/", "file:src/main/resources/static/uploads/", "classpath:/static/uploads/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(admin).addPathPatterns("/admin/**").excludePathPatterns("/admin/login");
    }

}
