-- V1__create_examination_tables.sql
-- Migration inicial para o módulo de exames ocupacionais

-- Tabela base de exames
CREATE TABLE examination (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    company_id UUID NOT NULL,
    technician_id UUID NOT NULL,
    type VARCHAR(50) NOT NULL,
    motive VARCHAR(50) NOT NULL,
    examination_date DATE NOT NULL,
    examination_time TIME NOT NULL,
    result VARCHAR(20) NOT NULL, -- APTO, INAPTO
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT, FINALIZED, CANCELLED
    observations TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finalized_at TIMESTAMP,
    finalized_by UUID
);

-- Snapshot do empregado no momento do exame (para documento autossuficiente)
CREATE TABLE examination_employee_snapshot (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    full_name VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) NOT NULL,
    registration VARCHAR(50) NOT NULL,
    company_name VARCHAR(255) NOT NULL,
    area VARCHAR(100),
    sector VARCHAR(100),
    position VARCHAR(100),
    birth_date DATE,
    phone VARCHAR(20),
    email VARCHAR(255)
);

-- Snapshot do técnico no momento do exame
CREATE TABLE examination_technician_snapshot (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    coren VARCHAR(50) NOT NULL
);

-- Snapshot da empresa no momento do exame
CREATE TABLE examination_company_snapshot (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL
);

-- Exame Toxicológico (Urina)
CREATE TABLE toxicological_exam (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    collector_name VARCHAR(255) NOT NULL,
    collector_coren VARCHAR(50) NOT NULL,
    collection_date DATE NOT NULL,
    collection_time TIME NOT NULL,
    urine_temperature DECIMAL(4,1), -- em Celsius, ex: 36.5
    medications TEXT,
    test_result VARCHAR(20) NOT NULL, -- NEGATIVO, POSITIVO
    positive_substances TEXT, -- substâncias detectadas se positivo
    final_result VARCHAR(20) NOT NULL, -- APTO, INAPTO
    examiner_signature TEXT, -- base64 ou texto
    signature_date DATE
);

-- Termo de Anuência Toxicológico
CREATE TABLE toxicological_consent (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    employee_full_name VARCHAR(255) NOT NULL,
    employee_birth_date DATE,
    employee_company VARCHAR(255) NOT NULL,
    employee_registration VARCHAR(50) NOT NULL,
    employee_contact VARCHAR(255),
    consent_text TEXT NOT NULL,
    employee_signature TEXT, -- base64 ou texto
    signature_date DATE
);

-- Exame Etilômetro (Bafômetro)
CREATE TABLE breathalyzer_exam (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    examiner_name VARCHAR(255) NOT NULL,
    examiner_coren VARCHAR(50) NOT NULL,
    test_date DATE NOT NULL,
    test_time TIME NOT NULL,
    device_number VARCHAR(50) NOT NULL,
    detected_value DECIMAL(6,3) NOT NULL, -- mg/l
    test_number INTEGER NOT NULL,
    occurrences TEXT,
    final_result VARCHAR(20) NOT NULL, -- APTO, INAPTO
    examiner_signature TEXT,
    signature_date DATE
);

-- Termo de Anuência Etilômetro
CREATE TABLE breathalyzer_consent (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    employee_full_name VARCHAR(255) NOT NULL,
    employee_birth_date DATE,
    employee_company VARCHAR(255) NOT NULL,
    employee_registration VARCHAR(50) NOT NULL,
    employee_contact VARCHAR(255),
    consent_text TEXT NOT NULL,
    employee_signature TEXT,
    signature_date DATE
);

-- Ensaio de Vedação Qualitativo de EPR
CREATE TABLE respirator_fit_test (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    examination_id UUID NOT NULL UNIQUE REFERENCES examination(id) ON DELETE CASCADE,
    
    -- Identificação
    employee_name VARCHAR(255) NOT NULL,
    employee_r3 VARCHAR(50),
    test_date DATE NOT NULL,
    extension VARCHAR(50),
    sector_signal VARCHAR(100),
    function VARCHAR(100),
    
    -- Tipo de teste sensitivo
    sensitive_test_type VARCHAR(50) NOT NULL, -- FUMOS_IRRITANTES, SACARINA, BITREX, OUTRO
    sensitive_test_other_description TEXT,
    
    -- Respirador
    respirator_evaluated_without_valve BOOLEAN NOT NULL DEFAULT TRUE,
    respirator_model VARCHAR(100) NOT NULL,
    respirator_ca VARCHAR(50) NOT NULL,
    
    -- Tipo de respirador
    respirator_type VARCHAR(50) NOT NULL, -- QUARTER_FACE, HALF_FACE, FULL_FACE, NO_MAINTENANCE, PFF1, PFF2, PFF3
    
    -- Tamanho
    respirator_size VARCHAR(20) NOT NULL, -- P, M, G, UNICO
    
    -- Filtro 1
    filter1_model VARCHAR(100),
    filter1_ca VARCHAR(50),
    filter1_indicated_date DATE,
    
    -- Filtro 2
    filter2_model VARCHAR(100),
    filter2_ca VARCHAR(50),
    filter2_indicated_date DATE,
    
    -- Número de bombeadas
    pump_count INTEGER NOT NULL, -- 10, 20, 30
    
    -- Correção de visão
    vision_correction VARCHAR(50) NOT NULL, -- OCULOS, LENTE_CONTATO, NA
    
    -- Teste qualitativo de vedação
    positive_pressure_test VARCHAR(20) NOT NULL, -- SATISFACTORIO, DEFICIENTE, NA
    negative_pressure_test VARCHAR(20) NOT NULL, -- SATISFACTORIO, DEFICIENTE, NA
    
    -- Resultado do teste
    test_result VARCHAR(20) NOT NULL, -- SATISFACTORIO, DEFICIENTE
    
    -- Exercícios (7 exercícios)
    exercise_1_normal_breathing BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_2_deep_breathing BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_3_head_side_to_side BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_4_head_up_down BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_5_read_text BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_6_walk_in_place BOOLEAN NOT NULL DEFAULT FALSE,
    exercise_7_normal_breathing_again BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Comentários e agentes de risco
    comments TEXT,
    risk_agents TEXT,
    
    -- Uso do respirador
    usage_hours_per_day INTEGER,
    usage_days_per_week INTEGER,
    
    -- Esforço físico
    physical_effort_over_17kg BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Aceitação do respirador pelo empregado
    respirator_acceptance VARCHAR(20) NOT NULL, -- APROVADO, REPROVADO
    test_operator_name VARCHAR(255),
    test_operator_registration VARCHAR(50),
    employee_signature TEXT,
    
    -- Adaptação após 7 dias (etapa posterior, opcional)
    adaptation_approved BOOLEAN,
    adaptation_date DATE,
    adaptation_signature TEXT,
    
    -- Avaliação médica para uso de respiradores
    medical_facial_deformities BOOLEAN NOT NULL DEFAULT FALSE,
    medical_pulmonary_diseases BOOLEAN NOT NULL DEFAULT FALSE,
    medical_cardiovascular_diseases BOOLEAN NOT NULL DEFAULT FALSE,
    medical_neurological_diseases BOOLEAN NOT NULL DEFAULT FALSE,
    medical_psychiatric_conditions BOOLEAN NOT NULL DEFAULT FALSE,
    medical_other_conditions BOOLEAN NOT NULL DEFAULT FALSE,
    medical_other_description TEXT,
    
    -- Espirometria (dentro da avaliação médica)
    spirometry_performed BOOLEAN NOT NULL DEFAULT FALSE,
    spirometry_date DATE,
    spirometry_result VARCHAR(20), -- NORMAL, ANORMAL
    spirometry_description TEXT,
    
    -- Resultado da avaliação médica
    medical_evaluation_result INTEGER NOT NULL, -- 1, 2, 3, 4
    medical_restriction_type TEXT, -- para resultado 3
    next_test_date DATE,
    next_spirometry_date DATE,
    medical_evaluation_city VARCHAR(100),
    medical_evaluation_date DATE,
    medical_signature TEXT
);

-- Índices para performance
CREATE INDEX idx_examination_employee_id ON examination(employee_id);
CREATE INDEX idx_examination_company_id ON examination(company_id);
CREATE INDEX idx_examination_technician_id ON examination(technician_id);
CREATE INDEX idx_examination_type ON examination(type);
CREATE INDEX idx_examination_date ON examination(examination_date);
CREATE INDEX idx_examination_status ON examination(status);
CREATE INDEX idx_examination_created_at ON examination(created_at);

-- Trigger para updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_examination_updated_at
    BEFORE UPDATE ON examination
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();