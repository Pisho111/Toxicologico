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
        if (users.countByRoleAndStatus(UserRole.ADMIN, UserStatus.ACTIVE) > 0) {
            return;
        }

        String name = required("INITIAL_ADMIN_NAME");
        String email = required("INITIAL_ADMIN_EMAIL");
        String registration = required("INITIAL_ADMIN_REGISTRATION");
        String password = required("INITIAL_ADMIN_PASSWORD");
        if (!INITIAL_REGISTRATION.equalsIgnoreCase(registration.trim())) {
            throw new IllegalStateException("INITIAL_ADMIN_REGISTRATION must be ADM001.");
        }
        AuthService.validateNewPassword(password);

        UserEntity initialAdmin = users.findByAccessRegistration(INITIAL_REGISTRATION).orElse(null);
        if (initialAdmin != null && initialAdmin.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("ADM001 is already assigned to a non-ADMIN user.");
        }
        if (initialAdmin == null) {
            initialAdmin = new UserEntity(name.trim(), email.trim(), email.trim().toLowerCase(Locale.ROOT),
                    INITIAL_REGISTRATION, UserRole.ADMIN, ProfessionalType.ADMIN, null, null,
                    passwordEncoder.encode(password), "SYSTEM");
        } else {
            initialAdmin.setFullName(name.trim());
            initialAdmin.setEmail(email.trim());
            initialAdmin.setEmailNormalized(email.trim().toLowerCase(Locale.ROOT));
            initialAdmin.setPasswordHash(passwordEncoder.encode(password));
            initialAdmin.setStatus(UserStatus.ACTIVE);
            initialAdmin.setMustChangePassword(true);
            initialAdmin.setFailedLoginAttempts(0);
            initialAdmin.setLockedUntil(null);
        }

        users.saveAndFlush(initialAdmin);
        audit.record(AuthAuditEventType.USER_CREATED, null, initialAdmin);
    }

    private String required(String key) {
        String value = environment.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required environment variable: " + key);
        }
        return value;
    }
}