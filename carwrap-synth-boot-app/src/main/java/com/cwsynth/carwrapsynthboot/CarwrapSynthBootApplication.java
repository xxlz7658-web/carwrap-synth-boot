package com.cwsynth.carwrapsynthboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class CarwrapSynthBootApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarwrapSynthBootApplication.class, args);
    }

}
