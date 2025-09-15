package com.dental;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DentalManagementSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(DentalManagementSystemApplication.class, args);
    }
}
