package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ItemStore;
import com.twinstack.pantrykeep.domain.UserStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class PantryWebConfig implements WebMvcConfigurer {

    private final String corsOrigin;

    public PantryWebConfig(@Value("${pantrykeep.cors.allowed-origin}") String corsOrigin) {
        this.corsOrigin = corsOrigin;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(corsOrigin)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    @Bean
    public Clock clock(@Value("${pantrykeep.zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean(destroyMethod = "close")
    public ItemStore itemStore(@Value("${pantrykeep.db-path}") String dbPath) {
        return ItemStore.open(Path.of(dbPath));
    }

    @Bean(destroyMethod = "close")
    public UserStore userStore(@Value("${pantrykeep.db-path}") String dbPath) {
        return UserStore.open(Path.of(dbPath));
    }
}
