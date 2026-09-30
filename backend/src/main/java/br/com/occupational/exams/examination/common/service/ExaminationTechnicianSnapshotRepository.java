package br.com.occupational.exams.examination.common.service;

import br.com.occupational.exams.examination.common.ExaminationTechnicianSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExaminationTechnicianSnapshotRepository extends JpaRepository<ExaminationTechnicianSnapshot, UUID> {
    Optional<ExaminationTechnicianSnapshot> findByExaminationId(UUID examinationId);
}