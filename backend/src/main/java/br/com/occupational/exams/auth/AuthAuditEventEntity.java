package br.com.occupational.exams.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "auth_audit_events")
public class AuthAuditEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 40)
    private AuthAuditEventType eventType;

    @ManyToOne
    @JoinColumn(name = "actor_user_id")
    private UserEntity actor;

    @ManyToOne
    @JoinColumn(name = "target_user_id")
    private UserEntity target;

    @Column(length = 512)
    private String details;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private LocalDateTime occurredAt = LocalDateTime.now();

    protected AuthAuditEventEntity() {
    }

    public AuthAuditEventEntity(AuthAuditEventType eventType, UserEntity actor, UserEntity target) {
        this.eventType = eventType;
        this.actor = actor;
        this.target = target;
    }

    public AuthAuditEventEntity(AuthAuditEventType eventType, UserEntity actor, UserEntity target, String details) {
        this(eventType, actor, target);
        this.details = details;
    }

    public Long getId() { return id; }
    public AuthAuditEventType getEventType() { return eventType; }
    public UserEntity getActor() { return actor; }
    public UserEntity getTarget() { return target; }
    public String getDetails() { return details; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}