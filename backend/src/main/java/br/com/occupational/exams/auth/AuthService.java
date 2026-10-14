package br.com.occupational.exams.auth;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthService.class);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_MINUTES = 15;
    private static final int CHALLENGE_MINUTES = 5;

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthAuditService audit;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, AuthAuditService audit) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.audit = audit;
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthDtos.IdentifyResponse identify(String identifier, HttpSession session) {
        String normalized = identifier == null ? "" : identifier.strip();
        String identifierType = normalized.contains("@") ? "EMAIL" : "REGISTRATION";
        LOGGER.info("AUTH_IDENTIFY_STARTED type={}", identifierType);

        List<UserEntity> matchedUsers;
        if ("EMAIL".equals(identifierType)) {
            matchedUsers = users.findAllByEmailIdentifier(normalized.toLowerCase(Locale.ROOT));
        } else {
            matchedUsers = users.findByAccessRegistration(normalized.toUpperCase(Locale.ROOT))
                    .map(List::of)
                    .orElseGet(List::of);
        }
        List<UserEntity> candidates = matchedUsers.stream()
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .toList();

        String outcome = candidates.isEmpty()
                ? (matchedUsers.isEmpty() ? "NOT_FOUND" : "INACTIVE")
                : "SUCCESS";
        LOGGER.info("AUTH_IDENTIFY_LOOKUP_COMPLETED type={} match_count={} active_match_count={} outcome={}",
                identifierType, matchedUsers.size(), candidates.size(), outcome);

        if (candidates.isEmpty()) {
            audit.record(AuthAuditEventType.LOGIN_FAILURE, null, null);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidade não encontrada ou indisponível.");
        }

        String challengeId = UUID.randomUUID().toString();
        session.setAttribute(challengeKey(challengeId), new LoginChallenge(
                candidates.stream().map(UserEntity::getId).toList(), LocalDateTime.now().plusMinutes(CHALLENGE_MINUTES)));
        List<AuthDtos.IdentityCandidate> identities = candidates.stream()
                .map(user -> new AuthDtos.IdentityCandidate(user.getId(), user.getFullName(),
                        user.getAccessRegistration(), user.getRole()))
                .toList();
        return new AuthDtos.IdentifyResponse(challengeId, identities.size() > 1, identities);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthenticatedUser login(AuthDtos.LoginRequest request, HttpSession session) {
        Object storedChallenge = session.getAttribute(challengeKey(request.challengeId()));
        if (!(storedChallenge instanceof LoginChallenge challenge)
                || challenge.expiresAt().isBefore(LocalDateTime.now())
                || !challenge.userIds().contains(request.userId())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Não foi possível validar a identidade.");
        }

        UserEntity user = users.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidade indisponível."));
        if (user.getStatus() != UserStatus.ACTIVE) {
            audit.record(AuthAuditEventType.LOGIN_FAILURE, null, user);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identidade indisponível.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(now)) {
            LOGGER.info("AUTH_LOGIN_OUTCOME=LOCKED");
            audit.record(AuthAuditEventType.LOGIN_FAILURE, null, user);
            throw new ResponseStatusException(HttpStatus.LOCKED, "Acesso temporariamente bloqueado.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                user.setLockedUntil(now.plusMinutes(LOCK_MINUTES));
            }
            audit.record(AuthAuditEventType.LOGIN_FAILURE, null, user);
            users.save(user);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Senha incorreta.");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(now);
        users.save(user);
        session.removeAttribute(challengeKey(request.challengeId()));
        audit.record(AuthAuditEventType.LOGIN_SUCCESS, user, user);
        return AuthenticatedUser.from(user);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public AuthenticatedUser changePassword(AuthenticatedUser principal, String currentPassword, String newPassword) {
        validateNewPassword(newPassword);
        UserEntity user = users.findById(principal.id())
                .filter(account -> account.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A senha atual está incorreta.");
        }
        if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Escolha uma senha diferente da atual.");
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        users.save(user);
        audit.record(AuthAuditEventType.PASSWORD_CHANGED, user, user);
        return AuthenticatedUser.from(user);
    }

    @Transactional(readOnly = true)
    public AuthenticatedUser refreshPrincipal(AuthenticatedUser principal) {
        return users.findById(principal.id())
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .map(AuthenticatedUser::from)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public AuthDtos.UserView currentUser(AuthenticatedUser principal) {
        return users.findById(principal.id())
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .map(AuthDtos.UserView::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    static void validateNewPassword(String password) {
        if (password == null || password.length() < 12 || password.length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A senha deve ter entre 12 e 128 caracteres.");
        }
    }

    private String challengeKey(String challengeId) {
        return "login-challenge:" + challengeId;
    }
}
