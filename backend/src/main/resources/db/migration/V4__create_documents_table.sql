CREATE TABLE documents (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    document_type VARCHAR(32) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(128) NOT NULL,
    content BYTEA NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_documents_exam
        FOREIGN KEY (exam_id) REFERENCES exams(id) ON DELETE CASCADE,
    CONSTRAINT uq_documents_exam_type UNIQUE (exam_id, document_type)
);

CREATE INDEX idx_documents_exam_id ON documents (exam_id);
CREATE INDEX idx_documents_document_type ON documents (document_type);
