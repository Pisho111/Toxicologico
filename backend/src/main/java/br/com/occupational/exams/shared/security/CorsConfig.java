package br.com.occupational.exams.shared.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Fonte unica de configuracao CORS, consumida pelos SecurityFilterChain existentes
 * via http.cors(Customizer.withDefaults()) — que procura um bean CorsConfigurationSource.
 *
 * Origens permitidas (primeira opcao disponivel vence):
 * 1. APP_CORS_ALLOWED_ORIGINS — lista separada por virgula (variavel padrao do Railway)
 * 2. FRONTEND_URL — origem unica do frontend publico
 * 3. localhost:5173 / localhost:4173 — desenvolvimento local
 *
 * Origens sempre explicitas; allowCredentials=false; nunca "*" com credenciais.
 */
@Configuration
public class CorsConfig {

    static final List<String> LOCAL_DEVELOPMENT_ORIGINS =
            List.of("http://localhost:5173", "http://localhost:4173");

    private static final long MAX_AGE_SECONDS = 3600L;

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${APP_CORS_ALLOWED_ORIGINS:}") String appCorsAllowedOrigins,
            @Value("${FRONTEND_URL:}") String frontendUrl) {

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(resolveAllowedOrigins(appCorsAllowedOrigins, frontendUrl));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "Accept", "Authorization", "Origin"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(MAX_AGE_SECONDS);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    static List<String> resolveAllowedOrigins(String appCorsAllowedOrigins, String frontendUrl) {
        List<String> origins = splitOrigins(appCorsAllowedOrigins);
        if (!origins.isEmpty()) {
            return origins;
        }
        origins = splitOrigins(frontendUrl);
        if (!origins.isEmpty()) {
            return origins;
        }
        return LOCAL_DEVELOPMENT_ORIGINS;
    }

    private static List<String> splitOrigins(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
    }
}
