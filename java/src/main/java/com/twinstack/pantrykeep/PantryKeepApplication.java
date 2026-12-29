package com.twinstack.pantrykeep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point API Spring Boot. UI là React trong {@code java/web/}. Console Phase 4 vẫn chạy qua {@link App}.
 */
@SpringBootApplication
public class PantryKeepApplication {

    public static void main(String[] args) {
        SpringApplication.run(PantryKeepApplication.class, args);
    }
}
