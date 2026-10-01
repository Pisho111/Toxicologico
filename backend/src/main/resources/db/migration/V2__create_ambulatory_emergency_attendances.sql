CREATE TABLE ambulatory_emergency_attendances (
    id BIGSERIAL PRIMARY KEY,
    employee_id VARCHAR(128) NOT NULL,
    employee_name VARCHAR(255) NOT NULL,
    employee_registration VARCHAR(128),
    company_id VARCHAR(128),
    company_name VARCHAR(255) NOT NULL,
    requester VARCHAR(255),
    area VARCHAR(128),
    emergency_point VARCHAR(255),
    chief_complaint TEXT,
    past_medical_history TEXT,
    nursing_responsible VARCHAR(255),
    attendance_date DATE NOT NULL,
    attendance_time TIME NOT NULL,
    blood_pressure VARCHAR(32),
    heart_rate VARCHAR(32),
    respiratory_rate VARCHAR(32),
    oxygen_saturation VARCHAR(32),
    temperature VARCHAR(32),
    ecg VARCHAR(255),
    nursing_observations TEXT,
    clinical_anamnesis TEXT,
    medical_prescription TEXT,
    discharged BOOLEAN NOT NULL DEFAULT FALSE,
    cid VARCHAR(32),
    discharge_date DATE,
    discharge_time TIME,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    updated_by VARCHAR(255) NOT NULL
);

CREATE INDEX idx_attendance_employee ON ambulatory_emergency_attendances (employee_id);
CREATE INDEX idx_attendance_company ON ambulatory_emergency_attendances (company_id);
CREATE INDEX idx_attendance_date ON ambulatory_emergency_attendances (attendance_date);
CREATE INDEX idx_attendance_status ON ambulatory_emergency_attendances (status);