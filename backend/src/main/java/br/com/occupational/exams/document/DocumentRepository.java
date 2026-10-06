package br.com.occupational.exams.document;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {
    Optional<DocumentEntity> findByExamId(Long examId);

    Optional<DocumentEntity> findByExamIdAndDocumentType(Long examId, DocumentType documentType);
}
