package br.com.occupational.exams.shared.security;

import java.util.Arrays;
import java.util.List;

import br.com.occupational.exams.auth.UserRepository;
import br.com.occupational.exams.auth.UserSessionValidationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${APP_CORS_ALLOWED_ORIGINS:https://zoological-amazement-production-d772.up.railway.app,http://localhost:5173}") String allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Content-Type", "X-XSRF-TOKEN"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }

    @Bean
    CsrfTokenRepository csrfTokenRepository() {
                HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
                repository.setHeaderName("X-XSRF-TOKEN");
                return repository;
    }

        @Bean
        UserSessionValidationFilter userSessionValidationFilter(UserRepository users) {
                return new UserSessionValidationFilter(users);
        }

        @Bean
        FilterRegistrationBean<UserSessionValidationFilter> userSessionValidationFilterRegistration(
                        UserSessionValidationFilter filter) {
                FilterRegistrationBean<UserSessionValidationFilter> registration = new FilterRegistrationBean<>(filter);
                registration.setEnabled(false);
                return registration;
        }

    @Bean
        SecurityFilterChain securityFilterChain(HttpSecurity http, CsrfTokenRepository csrfTokenRepository,
                                                                                        UserSessionValidationFilter userSessionValidationFilter)
            throws Exception {
        return http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .addFilterAfter(userSessionValidationFilter, SecurityContextHolderFilter.class)
                .requestCache(AbstractHttpConfigurer::disable)
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf", "/api/auth/identify").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/identify", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").authenticated()
                        .requestMatchers("/api/admin/users/**", "/api/admin/audit/**").hasRole("ADMIN")
                        .requestMatchers("/api/comfort-surveys/**").hasAnyRole("ADMIN", "FONOAUDIOLOGA")
                        .requestMatchers(HttpMethod.GET, "/api/companies", "/api/technicians")
                        .hasAnyRole("ADMIN", "MEDICO", "ENFERMEIRO")
                        .requestMatchers(HttpMethod.GET, "/api/employees/**")
                        .hasAnyRole("ADMIN", "MEDICO", "ENFERMEIRO")
                        .requestMatchers("/api/employees/**").hasAnyRole("ADMIN", "ENFERMEIRO")
                        .requestMatchers("/api/dashboard/**").hasAnyRole("ADMIN", "MEDICO", "ENFERMEIRO")
                        .requestMatchers("/api/auth/password").authenticated()
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/api/exams/**", "/api/examinations/**")
                        .hasAnyRole("ADMIN", "MEDICO", "ENFERMEIRO")
                        .requestMatchers(HttpMethod.GET, "/api/attendances/**")
                        .hasAnyRole("ADMIN", "MEDICO", "ENFERMEIRO")
                        .requestMatchers(HttpMethod.POST, "/api/attendances/**")
                        .hasAnyRole("ADMIN", "ENFERMEIRO")
                        .requestMatchers(HttpMethod.PATCH, "/api/attendances/*/nursing")
                        .hasAnyRole("ADMIN", "ENFERMEIRO")
                        .requestMatchers(HttpMethod.PATCH, "/api/attendances/*/medical")
                        .hasAnyRole("ADMIN", "MEDICO")
                        .requestMatchers(HttpMethod.DELETE, "/api/attendances/**")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .build();
    }
}
