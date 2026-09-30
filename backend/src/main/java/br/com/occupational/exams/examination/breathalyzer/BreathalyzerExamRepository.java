package br.com.occupational.exams.examination.breathalyzer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface BreathalyzerExamRepository extends JpaRepository<BreathalyzerExam, UUID> {
}