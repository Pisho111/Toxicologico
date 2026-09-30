CREATE TABLE exams (
    id BIGSERIAL PRIMARY KEY,
    exam_type VARCHAR(32) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    employee_id VARCHAR(128) NOT NULL,
    employee_name VARCHAR(255) NOT NULL,
    employee_registration VARCHAR(128),
    employee_cpf VARCHAR(32),
    employee_birth_date DATE,
    company_id VARCHAR(128),
    company_name VARCHAR(255),
    employee_area VARCHAR(128),
    employee_contact VARCHAR(255),
    technician_id VARCHAR(128) NOT NULL,
    technician_name VARCHAR(255) NOT NULL,
    technician_coren VARCHAR(64) NOT NULL,
    reason VARCHAR(128) NOT NULL,
    performed_at TIMESTAMP,
    final_result VARCHAR(32),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE toxicological_urine_exams (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL UNIQUE,
    collection_date DATE NOT NULL,
    collection_time TIME NOT NULL,
    urine_temperature_celsius DOUBLE PRECISION NOT NULL,
    medications TEXT,
    urine_result VARCHAR(16) NOT NULL,
    positive_for TEXT,
    observation TEXT,
    examiner_signature_name VARCHAR(255),
    CONSTRAINT fk_toxicological_exam
        FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);

CREATE TABLE breathalyzer_exams (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL UNIQUE,
    performed_at TIMESTAMP NOT NULL,
    device_number VARCHAR(128) NOT NULL,
    detected_value_mg_l NUMERIC(6,2) NOT NULL,
    test_number VARCHAR(64) NOT NULL,
    occurrences TEXT,
    examiner_signature_name VARCHAR(255),
    CONSTRAINT fk_breathalyzer_exam
        FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE
);
