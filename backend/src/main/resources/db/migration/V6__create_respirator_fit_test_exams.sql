CREATE TABLE respirator_fit_test_exams (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL UNIQUE,

    -- Identificacao
    employee_r3 VARCHAR(128),
    extension VARCHAR(128),
    sector_signal VARCHAR(255),
    job_function VARCHAR(255),

    -- Tipo de teste sensitivo
    sensitive_test_type VARCHAR(64) NOT NULL,
    sensitive_test_other TEXT,

    -- Respirador
    respirator_evaluated_without_valve BOOLEAN NOT NULL,
    respirator_model VARCHAR(255) NOT NULL,
    respirator_ca VARCHAR(64) NOT NULL,
    respirator_type VARCHAR(64) NOT NULL,
    respirator_size VARCHAR(32) NOT NULL,

    -- Filtros
    filter1_model VARCHAR(255),
    filter1_ca VARCHAR(64),
    filter1_indicated_date DATE,
    filter2_model VARCHAR(255),
    filter2_ca VARCHAR(64),
    filter2_indicated_date DATE,

    -- Bombeadas / visao / vedacao
    pump_count INTEGER NOT NULL,
    vision_correction VARCHAR(64) NOT NULL,
    positive_pressure_test VARCHAR(32) NOT NULL,
    negative_pressure_test VARCHAR(32) NOT NULL,
    fit_test_result VARCHAR(32) NOT NULL,

    -- Exercicios
    exercise1_normal_breathing BOOLEAN NOT NULL,
    exercise2_deep_breathing BOOLEAN NOT NULL,
    exercise3_head_side_to_side BOOLEAN NOT NULL,
    exercise4_head_up_down BOOLEAN NOT NULL,
    exercise5_read_text BOOLEAN NOT NULL,
    exercise6_walk_in_place BOOLEAN NOT NULL,
    exercise7_normal_breathing_again BOOLEAN NOT NULL,

    -- Comentarios / risco / uso
    comments TEXT,
    risk_agents TEXT,
    usage_hours_per_day INTEGER,
    usage_days_per_week INTEGER,
    physical_effort_over_17kg BOOLEAN NOT NULL,

    -- Aceitacao / operador / assinatura
    respirator_acceptance VARCHAR(64) NOT NULL,
    test_operator_name VARCHAR(255),
    test_operator_registration VARCHAR(128),
    employee_signature VARCHAR(255),

    -- Adaptacao apos 7 dias
    adaptation_approved BOOLEAN,
    adaptation_date DATE,
    adaptation_signature VARCHAR(255),

    -- Avaliacao medica
    medical_facial_deformities BOOLEAN NOT NULL,
    medical_pulmonary_diseases BOOLEAN NOT NULL,
    medical_cardiovascular_diseases BOOLEAN NOT NULL,
    medical_neurological_diseases BOOLEAN NOT NULL,
    medical_psychiatric_conditions BOOLEAN NOT NULL,
    medical_other_conditions BOOLEAN NOT NULL,
    medical_other_description TEXT,
    spirometry_performed BOOLEAN NOT NULL,
    spirometry_date DATE,
    spirometry_result VARCHAR(32),
    spirometry_description TEXT,
    medical_evaluation_result INTEGER NOT NULL,
    medical_restriction_type VARCHAR(255),
    next_test_date DATE,
    next_spirometry_date DATE,
    medical_evaluation_city VARCHAR(255),
    medical_evaluation_date DATE,
    medical_signature VARCHAR(255),

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_respirator_fit_exam
        FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);

CREATE INDEX idx_respirator_fit_exam_id ON respirator_fit_test_exams (exam_id);
