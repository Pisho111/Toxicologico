package br.com.occupational.exams.shared.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class RailwayDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String databaseUrl = environment.getProperty("DATABASE_URL");

        if (databaseUrl == null || databaseUrl.isBlank()) {
            return;
        }

        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(databaseUrl);

        Map<String, Object> properties = new HashMap<>();
        properties.put("spring.datasource.url", connection.jdbcUrl());
        if (connection.username() != null) {
            properties.put("spring.datasource.username", connection.username());
        }
        if (connection.password() != null) {
            properties.put("spring.datasource.password", connection.password());
        }

        environment.getPropertySources().addFirst(
                new MapPropertySource("railway-database-url-normalizer", properties));
    }
}
