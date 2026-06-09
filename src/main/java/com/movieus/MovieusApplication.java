package com.movieus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.movieus.mapper")
@EnableScheduling  // 支持定时任务（推荐算法定期计算）
public class MovieusApplication {

    public static void main(String[] args) {
        SpringApplication.run(MovieusApplication.class, args);
    }
}
