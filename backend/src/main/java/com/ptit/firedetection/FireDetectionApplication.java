package com.ptit.firedetection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FireDetectionApplication {
    public static void main(String[] args) {
        SpringApplication.run(FireDetectionApplication.class, args);
    }
}
