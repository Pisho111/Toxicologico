package br.com.occupational.exams.examination;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<ExamEntity, Long> {

    long countByStatus(String status);

    long countByExamType(String examType);
}
