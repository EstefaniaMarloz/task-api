package com.estefania.taskapi.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.Map;

public class DatabaseUrlNormalizer implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String rawUrl = environment.getProperty("DATABASE_URL");
        if (rawUrl == null) return;

        String jdbcUrl;
        if (rawUrl.startsWith("postgres://")) {
            jdbcUrl = rawUrl.replace("postgres://", "jdbc:postgresql://");
        } else if (rawUrl.startsWith("postgresql://")) {
            jdbcUrl = "jdbc:" + rawUrl;
        } else {
            return;
        }

        environment.getPropertySources().addFirst(
                new MapPropertySource("railwayDatasource", Map.of("spring.datasource.url", jdbcUrl))
        );
    }
}
