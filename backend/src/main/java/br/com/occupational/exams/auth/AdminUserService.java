package br.com.occupational.exams.auth;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

@Service
public class AdminUserService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthAuditService audit;

    public AdminUserService(UserRepository users, PasswordEncoder passwordEncoder, AuthAuditService audit) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.UserView> listUsers() {
        return users.findAllByOrderByFullNameAsc().stream().map(AuthDtos.UserView::from).toList();
    }

    @Transactional
    public AuthDtos.TemporaryPasswordResponse createUser(AuthenticatedUser actor, AuthDtos.CreateUserRequest request) {
        String registration = normalizeRegistration(request.accessRegistration());
        if (users.findByAccessRegistration(registration).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O registro de acesso já está em uso.");
        }

        String temporaryPassword = generateTemporaryPassword();
        UserEntity user = new UserEntity(request.fullName().trim(), request.email().trim(),
                normalizeEmail(request.email()), registration, request.role(), request.professionalType(),
                trimToNull(request.professionalRegistration()), normalizeState(request.professionalRegistrationState()),
                passwordEncoder.encode(temporaryPassword), actor.accessRegistration());
        user.setMustChangePassword(true);
        try {
            users.saveAndFlush(user);
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "O registro de acesso já está em uso.");
        }
        audit.record(AuthAuditEventType.USER_CREATED, findActor(actor), user);
        return new AuthDtos.TemporaryPasswordResponse(AuthDtos.UserView.from(user), temporaryPassword);
    }

    @Transactional
    public AuthDtos.UserView updateUser(AuthenticatedUser actor, Long id, AuthDtos.UpdateUserRequest request) {
        UserEntity user = findUser(id);
        String registration = normalizeRegistration(request.accessRegistration());
        users.findByAccessRegistration(registration)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "O registro de acesso já está em uso.");
                });

        UserRole oldRole = user.getRole();
        UserStatus oldStatus = user.getStatus();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim());
        user.setEmailNormalized(normalizeEmail(request.email()));
        user.setAccessRegistration(registration);
        user.setRole(request.role());
        user.setProfessionalType(request.professionalType());
        user.setProfessionalRegistration(trimToNull(request.professionalRegistration()));
        user.setProfessionalRegistrationState(normalizeState(request.professionalRegistrationState()));
        user.setStatus(request.status());
        users.saveAndFlush(user);

        UserEntity actingUser = findActor(actor);
        audit.record(AuthAuditEventType.USER_UPDATED, actingUser, user);
        if (oldRole != user.getRole()) {
            audit.record(AuthAuditEventType.ROLE_CHANGED, actingUser, user);
        }
        if (oldStatus == UserStatus.ACTIVE && user.getStatus() == UserStatus.INACTIVE) {
            audit.record(AuthAuditEventType.USER_DEACTIVATED, actingUser, user);
        }
        return AuthDtos.UserView.from(user);
    }

    @Transactional
    public AuthDtos.TemporaryPasswordResponse resetPassword(AuthenticatedUser actor, Long id) {
        UserEntity user = findUser(id);
        String temporaryPassword = generateTemporaryPassword();
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setMustChangePassword(true);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        users.save(user);
        audit.record(AuthAuditEventType.PASSWORD_RESET_BY_ADMIN, findActor(actor), user);
        return new AuthDtos.TemporaryPasswordResponse(AuthDtos.UserView.from(user), temporaryPassword);
    }

    @Transactional(readOnly = true)
    public Page<AuthDtos.AuditEventView> listAudit(Pageable pageable) {
        return audit.list(pageable).map(AuthDtos.AuditEventView::from);
    }

    private UserEntity findUser(Long id) {
        return users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private UserEntity findActor(AuthenticatedUser actor) {
        return findUser(actor.id());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeRegistration(String registration) {
        return registration.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeState(String state) {
        return state == null || state.isBlank() ? null : state.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String generateTemporaryPassword() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}