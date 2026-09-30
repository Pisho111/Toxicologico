package br.com.occupational.exams.examination.common.service;

import br.com.occupational.exams.examination.common.ExaminationEmployeeSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExaminationEmployeeSnapshotRepository extends JpaRepository<ExaminationEmployeeSnapshot, UUID> {
    Optional<ExaminationEmployeeSnapshot> findByExaminationId(UUID examinationId);
}