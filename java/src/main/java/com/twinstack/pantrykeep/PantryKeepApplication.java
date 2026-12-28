package com.twinstack.pantrykeep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Phase 5 entry point: web Spring Boot + Thymeleaf. Console Phase 4 vẫn chạy qua {@link App}.
 */
@SpringBootApplication
public class PantryKeepApplication {

    public static void main(String[] args) {
        SpringApplication.run(PantryKeepApplication.class, args);
    }
}
