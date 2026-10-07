CREATE TABLE companies (
    id VARCHAR(128) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE company_areas (
    id BIGSERIAL PRIMARY KEY,
    company_id VARCHAR(128) NOT NULL,
    name VARCHAR(128) NOT NULL,
    CONSTRAINT fk_company_areas_company FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    CONSTRAINT uq_company_area UNIQUE (company_id, name)
);

CREATE INDEX idx_company_areas_company ON company_areas (company_id);

CREATE TABLE technicians (
    id VARCHAR(128) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    coren VARCHAR(64) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE employees (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    cpf VARCHAR(32) NOT NULL,
    cpf_digits VARCHAR(16) NOT NULL,
    registration VARCHAR(128) NOT NULL,
    company_id VARCHAR(128) NOT NULL,
    area VARCHAR(128),
    phone VARCHAR(64),
    email VARCHAR(255),
    birth_date DATE,
    position VARCHAR(255),
    sector VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_employees_company FOREIGN KEY (company_id) REFERENCES companies(id)
);

CREATE UNIQUE INDEX uq_employees_registration ON employees (registration);
CREATE INDEX idx_employees_full_name ON employees (full_name);
CREATE INDEX idx_employees_registration ON employees (registration);
CREATE INDEX idx_employees_cpf_digits ON employees (cpf_digits);
CREATE INDEX idx_employees_company ON employees (company_id);
CREATE INDEX idx_employees_active ON employees (active);

-- Seed: empresas e areas
INSERT INTO companies (id, name) VALUES
    ('aperam-south-america', 'Aperam South America'),
    ('aperam-bioenergia', 'Aperam Bioenergia'),
    ('souza-lima', 'Souza Lima'),
    ('vanservice', 'Vanservice'),
    ('convaco', 'Convaço');

INSERT INTO company_areas (company_id, name) VALUES
    ('aperam-south-america', 'GGS'),
    ('aperam-south-america', 'GGSB'),
    ('aperam-south-america', 'GSP'),
    ('aperam-south-america', 'GSPA'),
    ('aperam-south-america', 'GGSC'),
    ('souza-lima', 'GSP'),
    ('souza-lima', 'GSPA');

-- Seed: tecnicos
INSERT INTO technicians (id, name, coren) VALUES
    ('technician-mara', 'Mara', '1172088'),
    ('technician-marcelo', 'Marcelo', '248421'),
    ('technician-rodrigo', 'Rodrigo', '13099610');

-- Seed: empregados de demonstracao (dados reais, pesquisaveis)
INSERT INTO employees (full_name, cpf, cpf_digits, registration, company_id, area, active) VALUES
    ('Empregado Demonstração 01', '000.000.000-01', '00000000001', 'DEMO-001', 'aperam-south-america', 'GGS', TRUE),
    ('Empregado Demonstração 02', '000.000.000-02', '00000000002', 'DEMO-002', 'aperam-south-america', 'GSP', TRUE),
    ('Empregado Demonstração 03', '000.000.000-03', '00000000003', 'DEMO-003', 'souza-lima', 'GSPA', TRUE),
    ('Empregado Demonstração 04', '000.000.000-04', '00000000004', 'DEMO-004', 'vanservice', NULL, TRUE),
    ('Empregado Demonstração 05', '000.000.000-05', '00000000005', 'DEMO-005', 'convaco', NULL, FALSE),
    ('Empregado Demonstração 06', '000.000.000-06', '00000000006', 'DEMO-006', 'aperam-bioenergia', NULL, TRUE);
