package com.tjun;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tjun.mapper")
public class DinnerApplication {
    public static void main(String[] args) {
        SpringApplication.run(DinnerApplication.class, args);
    }
}
