package br.com.occupational.exams.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Valida a fonte de configuracao CORS usada pelos SecurityFilterChain.
 * Nao sobe contexto Spring: monta o bean com os mesmos parametros que o Spring injeta,
 * garantindo o comportamento do preflight sem banco de dados.
 */
class CorsConfigTest {

    private static final String RAILWAY_FRONTEND =
            "https://zoological-amazement-production-d772.up.railway.app";

    private CorsConfiguration configurationFor(String appCors, String frontendUrl) {
        CorsConfigurationSource source = new CorsConfig()
                .corsConfigurationSource(appCors, frontendUrl);
        assertThat(source).isInstanceOf(UrlBasedCorsConfigurationSource.class);
        return ((UrlBasedCorsConfigurationSource) source).getCorsConfigurations().get("/**");
    }

    @Test
    void preflightToxicologicalDevePermitirOrigemDoFrontend() {
        CorsConfiguration config = configurationFor(RAILWAY_FRONTEND, "");
        assertThat(config.checkOrigin(RAILWAY_FRONTEND)).isEqualTo(RAILWAY_FRONTEND);
    }

    @Test
    void preflightBreathalyzerDevePermitirOrigemDoFrontend() {
        CorsConfiguration config = configurationFor("", RAILWAY_FRONTEND);
        assertThat(config.checkOrigin(RAILWAY_FRONTEND)).isEqualTo(RAILWAY_FRONTEND);
    }

    @Test
    void origemDesconhecidaDeveSerRejeitada() {
        CorsConfiguration config = configurationFor(RAILWAY_FRONTEND, "");
        assertThat(config.checkOrigin("https://malicioso.example.com")).isNull();
    }

    @Test
    void metodosNecessariosPermitidos() {
        CorsConfiguration config = configurationFor(RAILWAY_FRONTEND, "");
        List<HttpMethod> allowedMethods = config.checkHttpMethod(HttpMethod.POST);
        for (HttpMethod method : List.of(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT,
                HttpMethod.PATCH, HttpMethod.DELETE, HttpMethod.OPTIONS)) {
            assertThat(allowedMethods)
                    .as("metodo %s deve ser permitido", method)
                    .contains(method);
        }
    }

    @Test
    void headersNecessariosPermitidos() {
        CorsConfiguration config = configurationFor(RAILWAY_FRONTEND, "");
        assertThat(config.checkHeaders(List.of("Content-Type"))).containsExactly("Content-Type");
        assertThat(config.checkHeaders(List.of("Accept"))).containsExactly("Accept");
        assertThat(config.checkHeaders(List.of("Authorization"))).containsExactly("Authorization");
        assertThat(config.checkHeaders(List.of("Origin"))).containsExactly("Origin");
    }

    @Test
    void multiplasOrigensSeparadasPorVirgula() {
        CorsConfiguration config = configurationFor(
                RAILWAY_FRONTEND + ", http://localhost:5173", "");
        assertThat(config.checkOrigin(RAILWAY_FRONTEND)).isEqualTo(RAILWAY_FRONTEND);
        assertThat(config.checkOrigin("http://localhost:5173")).isEqualTo("http://localhost:5173");
    }

    @Test
    void credenciaisNuncaComWildcard() {
        CorsConfiguration config = configurationFor(RAILWAY_FRONTEND, "");
        assertThat(config.getAllowCredentials()).isFalse();
        assertThat(config.getAllowedOrigins()).doesNotContain("*");
    }

    @Test
    void fallbackParaLocalhostQuandoNadaConfigurado() {
        CorsConfiguration config = configurationFor("", "");
        assertThat(config.checkOrigin("http://localhost:5173")).isEqualTo("http://localhost:5173");
        assertThat(config.checkOrigin("http://localhost:4173")).isEqualTo("http://localhost:4173");
    }
}
