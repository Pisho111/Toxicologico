package br.com.occupational.exams.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "app_users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 255)
    private String fullName;

    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "email_normalized", nullable = false, length = 320)
    private String emailNormalized;

    @Column(name = "access_registration", nullable = false, unique = true, length = 40)
    private String accessRegistration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "professional_type", nullable = false, length = 32)
    private ProfessionalType professionalType;

    @Column(name = "professional_registration", length = 64)
    private String professionalRegistration;

    @Column(name = "professional_registration_state", length = 2)
    private String professionalRegistrationState;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "failed_login_attempts", nullable = false)
    private int failedLoginAttempts;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by", nullable = false, updatable = false, length = 255)
    private String createdBy;

    protected UserEntity() {
    }

    public UserEntity(String fullName, String email, String emailNormalized, String accessRegistration,
                      UserRole role, ProfessionalType professionalType, String professionalRegistration,
                      String professionalRegistrationState, String passwordHash, String createdBy) {
        this.fullName = fullName;
        this.email = email;
        this.emailNormalized = emailNormalized;
        this.accessRegistration = accessRegistration;
        this.role = role;
        this.professionalType = professionalType;
        this.professionalRegistration = professionalRegistration;
        this.professionalRegistrationState = professionalRegistrationState;
        this.passwordHash = passwordHash;
        this.createdBy = createdBy;
    }

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getEmailNormalized() { return emailNormalized; }
    public String getAccessRegistration() { return accessRegistration; }
    public UserRole getRole() { return role; }
    public ProfessionalType getProfessionalType() { return professionalType; }
    public String getProfessionalRegistration() { return professionalRegistration; }
    public String getProfessionalRegistrationState() { return professionalRegistrationState; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public UserStatus getStatus() { return status; }
    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }

    void setFullName(String fullName) { this.fullName = fullName; }
    void setEmail(String email) { this.email = email; }
    void setEmailNormalized(String emailNormalized) { this.emailNormalized = emailNormalized; }
    void setAccessRegistration(String accessRegistration) { this.accessRegistration = accessRegistration; }
    void setRole(UserRole role) { this.role = role; }
    void setProfessionalType(ProfessionalType professionalType) { this.professionalType = professionalType; }
    void setProfessionalRegistration(String professionalRegistration) { this.professionalRegistration = professionalRegistration; }
    void setProfessionalRegistrationState(String professionalRegistrationState) {
        this.professionalRegistrationState = professionalRegistrationState;
    }
    void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
    void setStatus(UserStatus status) { this.status = status; }
    void setFailedLoginAttempts(int failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }
    void setLockedUntil(LocalDateTime lockedUntil) { this.lockedUntil = lockedUntil; }
    void setLastLoginAt(LocalDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
}