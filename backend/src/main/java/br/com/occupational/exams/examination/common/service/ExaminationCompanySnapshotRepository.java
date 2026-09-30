package br.com.occupational.exams.examination.common.service;

import br.com.occupational.exams.examination.common.ExaminationCompanySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExaminationCompanySnapshotRepository extends JpaRepository<ExaminationCompanySnapshot, UUID> {
    Optional<ExaminationCompanySnapshot> findByExaminationId(UUID examinationId);
}