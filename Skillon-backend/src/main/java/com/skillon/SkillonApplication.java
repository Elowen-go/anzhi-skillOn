package com.skillon;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.skillon.mapper")
@EnableScheduling
public class SkillonApplication {
    public static void main(String[] args) {
        SpringApplication.run(SkillonApplication.class, args);
    }
}