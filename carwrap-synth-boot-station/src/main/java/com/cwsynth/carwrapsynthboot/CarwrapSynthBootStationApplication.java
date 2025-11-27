package com.cwsynth.carwrapsynthboot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI车衣换色系统 - 管理后台启动类
 * 
 * @author carwrap-synth
 * @since 2024-11-27
 */
@SpringBootApplication
@MapperScan("com.cwsynth.carwrapsynthboot.mapper")
public class CarwrapSynthBootStationApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarwrapSynthBootStationApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("🚀 管理后台启动成功！");
        System.out.println("📍 访问地址: http://localhost:8081");
        System.out.println("📚 API文档: http://localhost:8081/doc.html");
        System.out.println("========================================\n");
    }
}

