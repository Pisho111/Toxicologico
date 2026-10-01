package br.com.occupational.exams.shared.config;

import java.net.URI;
import java.util.LinkedHashMap;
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
        String sourceUrl = firstNonBlank(jdbcDatabaseUrl, databaseUrl);
        if (sourceUrl == null) {
            return;
        }

        NormalizedDatabaseUrl normalized = normalize(sourceUrl);
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("JDBC_DATABASE_URL", normalized.jdbcUrl());
        properties.put("spring.datasource.url", normalized.jdbcUrl());

        String username = firstNonBlank(
                environment.getProperty("PGUSER"),
                environment.getProperty("DB_USERNAME"),
                normalized.username());
        String password = firstNonBlank(
                environment.getProperty("PGPASSWORD"),
                environment.getProperty("DB_PASSWORD"),
                normalized.password());
        if (username != null) {
            properties.put("spring.datasource.username", username);
        }
        if (password != null) {
            properties.put("spring.datasource.password", password);
        }

        environment.getPropertySources().addFirst(
                new MapPropertySource("railway-database-url-normalizer", properties));
    }

    private static NormalizedDatabaseUrl normalize(String url) {
        String trimmed = url.trim();
        if (trimmed.startsWith(JDBC_PREFIX)) {
            return new NormalizedDatabaseUrl(trimmed, null, null);
        }
        if (trimmed.startsWith("postgresql://") || trimmed.startsWith("postgres://")) {
            URI uri = URI.create(trimmed);
            String host = uri.getHost();
            if (host == null) {
                throw new IllegalArgumentException("DATABASE_URL must contain a valid PostgreSQL host.");
            }

            String jdbcHost = host.contains(":") ? "[" + host + "]" : host;
            StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://").append(jdbcHost);
            if (uri.getPort() >= 0) {
                jdbcUrl.append(':').append(uri.getPort());
            }
            if (uri.getRawPath() != null) {
                jdbcUrl.append(uri.getRawPath());
            }
            if (uri.getRawQuery() != null) {
                jdbcUrl.append('?').append(uri.getRawQuery());
            }

            String userInfo = uri.getUserInfo();
            int passwordSeparator = userInfo == null ? -1 : userInfo.indexOf(':');
            String username = passwordSeparator < 0 ? userInfo : userInfo.substring(0, passwordSeparator);
            String password = passwordSeparator < 0 ? null : userInfo.substring(passwordSeparator + 1);
            return new NormalizedDatabaseUrl(jdbcUrl.toString(), username, password);
        }
        return new NormalizedDatabaseUrl(trimmed, null, null);
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private record NormalizedDatabaseUrl(String jdbcUrl, String username, String password) {
    }
}
