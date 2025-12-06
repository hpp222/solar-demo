package com.solar.monitor.web;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application entry point
 * Note: @SpringBootApplication component scanning behavior changed in Spring Boot 3.x
 */
@SpringBootApplication(scanBasePackages = "com.solar.monitor")
@MapperScan("com.solar.monitor.service.mapper")
public class MonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(MonitorApplication.class, args);
    }
}