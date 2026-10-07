package br.com.occupational.exams.auth;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class InitialAdminBootstrapTests {

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthAuditService audit;

    @Autowired
    private AuthService authService;

    @Autowired
    private Environment environment;

    @AfterEach
    void cleanUp() {
        users.deleteAll();
    }

    @BeforeEach
    void ensureCleanDatabase() {
        // Suporte a execucao em suíte: outros testes podem semear ADM001
        // com estado divergente; o bootstrap e idempotente e nao recriaria.
        users.deleteAll();
    }

    @Test
    void createsPrimaryAndSecondaryAdminsAndRunsIdempotently() {
        MockEnvironment mockEnvironment = new MockEnvironment()
                .withProperty("INITIAL_ADMIN_NAME", "Admin")
                .withProperty("INITIAL_ADMIN_EMAIL", "same@example.test")
                .withProperty("INITIAL_ADMIN_REGISTRATION", "ADM001")
                .withProperty("INITIAL_ADMIN_PASSWORD", "StrongPassword-123")
                .withProperty("INITIAL_ADMIN_2_NAME", "Admin Two")
                .withProperty("INITIAL_ADMIN_2_EMAIL", "same@example.test")
                .withProperty("INITIAL_ADMIN_2_REGISTRATION", "ADM002")
                .withProperty("INITIAL_ADMIN_2_PASSWORD", "StrongPassword-456");

        InitialAdminBootstrap bootstrap = new InitialAdminBootstrap(users, passwordEncoder, audit, mockEnvironment);

        bootstrap.run(new org.springframework.boot.DefaultApplicationArguments());
        bootstrap.run(new org.springframework.boot.DefaultApplicationArguments());

        assertThat(users.countByRoleAndStatus(UserRole.ADMIN, UserStatus.ACTIVE)).isEqualTo(2);
        assertThat(users.findByAccessRegistration("ADM001")).isPresent();
        assertThat(users.findByAccessRegistration("ADM002")).isPresent();

        UserEntity primary = users.findByAccessRegistration("ADM001").orElseThrow();
        UserEntity secondary = users.findByAccessRegistration("ADM002").orElseThrow();

        assertThat(primary.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(secondary.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(primary.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(secondary.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(primary.isMustChangePassword()).isTrue();
        assertThat(secondary.isMustChangePassword()).isTrue();
        assertThat(passwordEncoder.matches("StrongPassword-123", primary.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("StrongPassword-456", secondary.getPasswordHash())).isTrue();
    }

    @Test
    void identifiesPrimaryAndSecondaryAdminsAndSharedEmailSelection() {
        MockEnvironment mockEnvironment = new MockEnvironment()
                .withProperty("INITIAL_ADMIN_NAME", "Admin")
                .withProperty("INITIAL_ADMIN_EMAIL", "shared-admin@example.test")
                .withProperty("INITIAL_ADMIN_REGISTRATION", "ADM001")
                .withProperty("INITIAL_ADMIN_PASSWORD", "StrongPassword-123")
                .withProperty("INITIAL_ADMIN_2_NAME", "Admin Two")
                .withProperty("INITIAL_ADMIN_2_EMAIL", "shared-admin@example.test")
                .withProperty("INITIAL_ADMIN_2_REGISTRATION", "ADM002")
                .withProperty("INITIAL_ADMIN_2_PASSWORD", "StrongPassword-456");

        InitialAdminBootstrap bootstrap = new InitialAdminBootstrap(users, passwordEncoder, audit, mockEnvironment);
        bootstrap.run(new org.springframework.boot.DefaultApplicationArguments());

        HttpSession session = new MockHttpSession();
        var byRegistrationOne = authService.identify("ADM001", session);
        var byRegistrationTwo = authService.identify("ADM002", session);
        assertThat(byRegistrationOne.selectionRequired()).isFalse();
        assertThat(byRegistrationTwo.selectionRequired()).isFalse();
        assertThat(byRegistrationOne.users()).extracting(AuthDtos.IdentityCandidate::accessRegistration).contains("ADM001");
        assertThat(byRegistrationTwo.users()).extracting(AuthDtos.IdentityCandidate::accessRegistration).contains("ADM002");

        var sharedEmail = authService.identify("shared-admin@example.test", new MockHttpSession());
        assertThat(sharedEmail.selectionRequired()).isTrue();
        assertThat(sharedEmail.users()).extracting(AuthDtos.IdentityCandidate::accessRegistration)
                .containsExactlyInAnyOrder("ADM001", "ADM002");
    }
}
