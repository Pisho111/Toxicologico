package br.com.occupational.exams.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
@Profile("!test")
public class InitialAdminBootstrap implements ApplicationRunner {

    private static final String INITIAL_REGISTRATION = "ADM001";
    private static final String SECONDARY_INITIAL_REGISTRATION = "ADM002";

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthAuditService audit;
    private final Environment environment;

    public InitialAdminBootstrap(UserRepository users, PasswordEncoder passwordEncoder,
                                 AuthAuditService audit, Environment environment) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensurePrimaryAdmin();
        ensureSecondaryAdmin();
    }

    private void ensurePrimaryAdmin() {
        String name = getRequiredProperty("INITIAL_ADMIN_NAME");
        String email = getRequiredProperty("INITIAL_ADMIN_EMAIL");
        String registration = getRequiredProperty("INITIAL_ADMIN_REGISTRATION");
        String password = getRequiredProperty("INITIAL_ADMIN_PASSWORD");

        if (!INITIAL_REGISTRATION.equalsIgnoreCase(registration.trim())) {
            throw new IllegalStateException("INITIAL_ADMIN_REGISTRATION must be ADM001.");
        }

        UserEntity existing = users.findByAccessRegistration(INITIAL_REGISTRATION).orElse(null);
        if (existing != null) {
            if (existing.getRole() != UserRole.ADMIN) {
                throw new IllegalStateException("ADM001 is already assigned to a non-ADMIN user.");
            }
            return;
        }

        createAdministrativeUser(name, email, INITIAL_REGISTRATION, password);
    }

    private void ensureSecondaryAdmin() {
        String name = environment.getProperty("INITIAL_ADMIN_2_NAME");
        if (name == null || name.isBlank()) {
            return;
        }

        String email = environment.getProperty("INITIAL_ADMIN_2_EMAIL");
        String registration = environment.getProperty("INITIAL_ADMIN_2_REGISTRATION", SECONDARY_INITIAL_REGISTRATION).trim();
        String password = environment.getProperty("INITIAL_ADMIN_2_PASSWORD");

        if (email == null || email.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: INITIAL_ADMIN_2_EMAIL");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: INITIAL_ADMIN_2_PASSWORD");
        }

        UserEntity existing = users.findByAccessRegistration(registration).orElse(null);
        if (existing != null) {
            if (existing.getRole() != UserRole.ADMIN) {
                throw new IllegalStateException(registration + " is already assigned to a non-ADMIN user.");
            }
            return;
        }

        createAdministrativeUser(name, email, registration, password);
    }

    private void createAdministrativeUser(String name, String email, String registration, String password) {
        AuthService.validateNewPassword(password);

        UserEntity user = new UserEntity(name.trim(), email.trim(), email.trim().toLowerCase(Locale.ROOT),
                registration.trim().toUpperCase(Locale.ROOT), UserRole.ADMIN, ProfessionalType.ADMIN,
                null, null, passwordEncoder.encode(password), "SYSTEM");
        user.setStatus(UserStatus.ACTIVE);
        user.setMustChangePassword(true);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);

        users.saveAndFlush(user);
        audit.record(AuthAuditEventType.USER_CREATED, null, user);
    }

    private String getRequiredProperty(String key) {
        String value = environment.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }
}