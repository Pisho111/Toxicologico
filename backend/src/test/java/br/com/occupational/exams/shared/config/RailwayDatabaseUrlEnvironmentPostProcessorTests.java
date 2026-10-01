package br.com.occupational.exams.shared.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

class RailwayDatabaseUrlEnvironmentPostProcessorTests {

    @Test
    void separatesCredentialsFromRailwayPostgresUrl() {
        var environment = new MockEnvironment()
                .withProperty("DATABASE_URL",
                        "postgresql://railway_user:p%40ss@postgres.railway.internal:5432/railway_db?sslmode=require");

        new RailwayDatabaseUrlEnvironmentPostProcessor()
                .postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://postgres.railway.internal:5432/railway_db?sslmode=require");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("railway_user");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("p@ss");
    }

    @Test
    void postgresEnvironmentCredentialsTakePrecedenceOverUrlCredentials() {
        var environment = new MockEnvironment()
                .withProperty("DATABASE_URL", "postgres://url_user:url_password@postgres.railway.internal/db")
                .withProperty("PGUSER", "pg_user")
                .withProperty("PGPASSWORD", "pg_password");

        new RailwayDatabaseUrlEnvironmentPostProcessor()
                .postProcessEnvironment(environment, new SpringApplication());

        assertThat(environment.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://postgres.railway.internal/db");
        assertThat(environment.getProperty("spring.datasource.username")).isEqualTo("pg_user");
        assertThat(environment.getProperty("spring.datasource.password")).isEqualTo("pg_password");
    }
}