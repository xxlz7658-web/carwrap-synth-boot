package com.cwsynth.carwrapsynthboot.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 小程序应用启动类
 */
@SpringBootApplication(scanBasePackages = "com.cwsynth.carwrapsynthboot")
public class AppApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}

