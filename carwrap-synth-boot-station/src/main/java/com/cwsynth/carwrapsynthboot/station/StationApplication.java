package com.cwsynth.carwrapsynthboot.station;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 管理后台启动类
 */
@SpringBootApplication(scanBasePackages = "com.cwsynth.carwrapsynthboot")
public class StationApplication {

    public static void main(String[] args) {
        SpringApplication.run(StationApplication.class, args);
    }
}

