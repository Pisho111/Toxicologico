CREATE TABLE app_users (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(320) NOT NULL,
    email_normalized VARCHAR(320) NOT NULL,
    access_registration VARCHAR(40) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'MEDICO', 'ENFERMEIRO')),
    professional_type VARCHAR(32) NOT NULL,
    professional_registration VARCHAR(64),
    professional_registration_state VARCHAR(2),
    password_hash VARCHAR(255) NOT NULL,
    must_change_password BOOLEAN NOT NULL DEFAULT TRUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')),
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until TIMESTAMP,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL
);

CREATE INDEX idx_app_users_email_normalized ON app_users (email_normalized);
CREATE INDEX idx_app_users_status_role ON app_users (status, role);

CREATE TABLE auth_audit_events (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(40) NOT NULL CHECK (event_type IN (
        'LOGIN_SUCCESS', 'LOGIN_FAILURE', 'PASSWORD_CHANGED', 'PASSWORD_RESET_BY_ADMIN',
        'USER_CREATED', 'USER_UPDATED', 'USER_DEACTIVATED', 'ROLE_CHANGED'
    )),
    actor_user_id BIGINT REFERENCES app_users(id) ON DELETE SET NULL,
    target_user_id BIGINT REFERENCES app_users(id) ON DELETE SET NULL,
    occurred_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_auth_audit_events_occurred_at ON auth_audit_events (occurred_at DESC);
CREATE INDEX idx_auth_audit_events_target_user ON auth_audit_events (target_user_id, occurred_at DESC);