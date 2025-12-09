package com.udhayan.flagship;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync
@EnableScheduling
public class FlagshipApplication {
    public static void main(String[] args) {
        SpringApplication.run(FlagshipApplication.class, args);
    }
}