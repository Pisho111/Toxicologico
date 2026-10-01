package br.com.occupational.exams.shared.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JdbcUrlNormalizerTest {

    @Test
    void normalizaUrlRailwayComUserinfo() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgresql://postgres:senha@postgres.railway.internal:5432/railway");

        assertEquals("jdbc:postgresql://postgres.railway.internal:5432/railway", connection.jdbcUrl());
        assertEquals("postgres", connection.username());
        assertEquals("senha", connection.password());
    }

    @Test
    void hostPortaDatabaseCorretos() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgres://usuario:senha%40segura@db.exemplo.com:6543/meubanco");

        assertEquals("jdbc:postgresql://db.exemplo.com:6543/meubanco", connection.jdbcUrl());
        assertEquals("usuario", connection.username());
        assertEquals("senha@segura", connection.password());
    }

    @Test
    void usaPortaPadraoQuandoAusente() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgresql://user:pass@host.com/banco");

        assertEquals("jdbc:postgresql://host.com:5432/banco", connection.jdbcUrl());
    }

    @Test
    void jdbcUrlNaoContemCredenciais() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgresql://postgres:senha@postgres.railway.internal:5432/railway");

        assertEquals(false, connection.jdbcUrl().contains("senha"));
        assertEquals(false, connection.jdbcUrl().contains("@"));
    }

    @Test
    void urlJdbcExistenteMantida() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "jdbc:postgresql://localhost:5432/occupational_exams");

        assertEquals("jdbc:postgresql://localhost:5432/occupational_exams", connection.jdbcUrl());
        assertEquals(null, connection.username());
        assertEquals(null, connection.password());
    }

    @Test
    void preservaQueryString() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgresql://user:pass@host.com:5432/db?sslmode=require");

        assertEquals("jdbc:postgresql://host.com:5432/db?sslmode=require", connection.jdbcUrl());
    }

    @Test
    void urlSemUserinfoNaoDefineCredenciais() {
        JdbcUrlNormalizer.NormalizedConnection connection = JdbcUrlNormalizer.normalize(
                "postgresql://postgres.railway.internal:5432/railway");

        assertEquals("jdbc:postgresql://postgres.railway.internal:5432/railway", connection.jdbcUrl());
        assertEquals(null, connection.username());
        assertEquals(null, connection.password());
    }
}
