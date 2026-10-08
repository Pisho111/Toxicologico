package br.com.occupational.exams.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.List;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record CsrfResponse(String token) {
    }

    public record IdentifyRequest(@NotBlank @Size(max = 320) String identifier) {
    }

    public record IdentityCandidate(Long id, String fullName, String accessRegistration, UserRole role) {
    }

    public record IdentifyResponse(String challengeId, boolean selectionRequired, List<IdentityCandidate> users) {
    }

    public record LoginRequest(@NotBlank String challengeId, @NotNull Long userId,
                               @NotBlank @Size(max = 128) String password) {
    }

    public record UserView(Long id, String fullName, String email, String accessRegistration, UserRole role,
                           ProfessionalType professionalType, String professionalRegistration,
                           String professionalRegistrationState, UserStatus status, boolean mustChangePassword,
                           int failedLoginAttempts, LocalDateTime lockedUntil, LocalDateTime lastLoginAt,
                           LocalDateTime createdAt, LocalDateTime updatedAt, String createdBy) {
        public static UserView from(UserEntity user) {
            return new UserView(user.getId(), user.getFullName(), user.getEmail(), user.getAccessRegistration(),
                    user.getRole(), user.getProfessionalType(), user.getProfessionalRegistration(),
                    user.getProfessionalRegistrationState(), user.getStatus(), user.isMustChangePassword(),
                    user.getFailedLoginAttempts(), user.getLockedUntil(), user.getLastLoginAt(),
                    user.getCreatedAt(), user.getUpdatedAt(), user.getCreatedBy());
        }
    }

    public record LoginResponse(UserView user) {
    }

    public record ChangePasswordRequest(@NotBlank @Size(max = 128) String currentPassword,
                                        @NotBlank @Size(min = 12, max = 128) String newPassword) {
    }

    public record CreateUserRequest(@NotBlank @Size(max = 255) String fullName,
                                    @NotBlank @Email @Size(max = 320) String email,
                                    @NotBlank @Size(max = 40) String accessRegistration,
                                    @NotNull UserRole role,
                                    @NotNull ProfessionalType professionalType,
                                    @Size(max = 64) String professionalRegistration,
                                    @Size(max = 2) String professionalRegistrationState) {
    }

    public record UpdateUserRequest(@NotBlank @Size(max = 255) String fullName,
                                    @NotBlank @Email @Size(max = 320) String email,
                                    @NotBlank @Size(max = 40) String accessRegistration,
                                    @NotNull UserRole role,
                                    @NotNull ProfessionalType professionalType,
                                    @Size(max = 64) String professionalRegistration,
                                    @Size(max = 2) String professionalRegistrationState,
                                    @NotNull UserStatus status) {
    }

    public record TemporaryPasswordResponse(UserView user, String temporaryPassword) {
    }

    public record AuditEventView(Long id, AuthAuditEventType eventType, Long actorUserId, String actorName,
                                 Long targetUserId, String targetName, String details, LocalDateTime occurredAt) {
        public static AuditEventView from(AuthAuditEventEntity event) {
            return new AuditEventView(event.getId(), event.getEventType(),
                    event.getActor() == null ? null : event.getActor().getId(),
                    event.getActor() == null ? "Sistema" : event.getActor().getFullName(),
                    event.getTarget() == null ? null : event.getTarget().getId(),
                    event.getTarget() == null ? null : event.getTarget().getFullName(), event.getDetails(), event.getOccurredAt());
        }
    }
}