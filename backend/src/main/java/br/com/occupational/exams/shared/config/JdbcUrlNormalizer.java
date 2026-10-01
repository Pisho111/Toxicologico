package br.com.occupational.exams.shared.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Normaliza URLs de banco fornecidas por plataformas de hospedagem (Railway, Heroku, Render)
 * para as propriedades padrao de DataSource do Spring Boot.
 *
 * Entrada:  postgresql://USER:***@HOST:PORT/DATABASE
 * Resultado: jdbc:postgresql://HOST:PORT/DATABASE com username/password separados.
 *
 * O userinfo (USER:PASSWORD) nunca permanece na JDBC URL: o driver PostgreSQL
 * nao aceita credenciais embutidas no host e falha com UnknownHostException.
 */
public final class JdbcUrlNormalizer {

    public record NormalizedConnection(String jdbcUrl, String username, String password) {
    }

    private static final int DEFAULT_POSTGRES_PORT = 5432;

    private JdbcUrlNormalizer() {
    }

    public static NormalizedConnection normalize(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            throw new IllegalArgumentException("URL de banco vazia");
        }
        String url = rawUrl.trim();

        // Ja esta no formato JDBC: mantem como esta, sem credenciais para extrair.
        if (url.startsWith("jdbc:")) {
            return new NormalizedConnection(url, null, null);
        }

        // Formatos aceitos: postgresql://... ou postgres://...
        if (!url.startsWith("postgresql://") && !url.startsWith("postgres://")) {
            throw new IllegalArgumentException("Formato de URL nao suportado: " + url);
        }

        // java.net.URI exige scheme:// e trata userinfo/host/port corretamente.
        URI uri = URI.create(url);

        String host = uri.getHost();
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("URL de banco sem host: " + url);
        }

        int port = uri.getPort() > 0 ? uri.getPort() : DEFAULT_POSTGRES_PORT;

        String path = uri.getPath() == null ? "" : uri.getPath();
        String database = path.startsWith("/") ? path.substring(1) : path;

        String jdbcUrl = "jdbc:postgresql://" + host + ":" + port;
        if (!database.isBlank()) {
            jdbcUrl += "/" + database;
        }

        // Query string (ex.: ?sslmode=require) deve ser preservada.
        if (uri.getRawQuery() != null && !uri.getRawQuery().isBlank()) {
            jdbcUrl += "?" + uri.getRawQuery();
        }

        String username = null;
        String password = null;
        String userInfo = uri.getUserInfo();
        if (userInfo != null && !userInfo.isBlank()) {
            int separator = userInfo.indexOf(':');
            if (separator >= 0) {
                username = decode(userInfo.substring(0, separator));
                password = decode(userInfo.substring(separator + 1));
            } else {
                username = decode(userInfo);
            }
        }

        return new NormalizedConnection(jdbcUrl, username, password);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
