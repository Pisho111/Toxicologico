ALTER TABLE auth_audit_events ADD COLUMN details VARCHAR(512);

CREATE TABLE hearing_protector_comfort_surveys (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    employee_name_snapshot VARCHAR(255) NOT NULL,
    employee_registration_snapshot VARCHAR(128) NOT NULL,
    survey_date DATE NOT NULL,
    protector_model VARCHAR(32) NOT NULL,
    comfort_answer VARCHAR(32) NOT NULL,
    fit_answer VARCHAR(32) NOT NULL,
    all_day_answer VARCHAR(16) NOT NULL,
    hearing_answer VARCHAR(32) NOT NULL,
    discomfort_answer VARCHAR(32) NOT NULL,
    discomfort_other VARCHAR(255),
    comments VARCHAR(4000),
    created_by_user_id BIGINT NOT NULL REFERENCES app_users(id),
    created_by_name_snapshot VARCHAR(255) NOT NULL,
    updated_by_user_id BIGINT NOT NULL REFERENCES app_users(id),
    updated_by_name_snapshot VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT hearing_survey_discomfort_other_check
        CHECK ((discomfort_answer = 'OTHER' AND discomfort_other IS NOT NULL) OR
               (discomfort_answer <> 'OTHER' AND discomfort_other IS NULL))
);

CREATE INDEX idx_hearing_surveys_employee_date
    ON hearing_protector_comfort_surveys (employee_id, survey_date DESC, id DESC);
CREATE INDEX idx_hearing_surveys_date
    ON hearing_protector_comfort_surveys (survey_date DESC, id DESC);