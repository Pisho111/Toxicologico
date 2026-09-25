package br.com.occupational.exams.shared.config;

import java.util.Map;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class RailwayDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String JDBC_PREFIX = "jdbc:";

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String jdbcDatabaseUrl = environment.getProperty("JDBC_DATABASE_URL");
        String databaseUrl = environment.getProperty("DATABASE_URL");

        if (jdbcDatabaseUrl != null && !jdbcDatabaseUrl.isBlank()) {
            return;
        }

        if (databaseUrl == null || databaseUrl.isBlank()) {
            return;
        }

        String normalized = normalize(databaseUrl);
        environment.getPropertySources().addFirst(
                new MapPropertySource(
                        "railway-database-url-normalizer",
                        Map.of("JDBC_DATABASE_URL", normalized, "spring.datasource.url", normalized)));
    }

    private static String normalize(String url) {
        String trimmed = url.trim();
        if (trimmed.startsWith(JDBC_PREFIX)) {
            return trimmed;
        }
        if (trimmed.startsWith("postgresql://") || trimmed.startsWith("postgres://")) {
            return JDBC_PREFIX + trimmed;
        }
        return trimmed;
    }
}
