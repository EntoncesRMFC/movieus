package com.movieus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.movieus.mapper")
public class MovieusApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieusApplication.class, args);
    }
}
