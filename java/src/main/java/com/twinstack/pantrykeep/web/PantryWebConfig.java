package com.twinstack.pantrykeep.web;

import com.twinstack.pantrykeep.domain.ItemStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class PantryWebConfig {

    @Bean
    public Clock clock(@Value("${pantrykeep.zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }

    @Bean(destroyMethod = "close")
    public ItemStore itemStore(@Value("${pantrykeep.db-path}") String dbPath) {
        return ItemStore.open(Path.of(dbPath));
    }
}
