package br.com.occupational.exams.examination.toxicological;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ToxicologicalExamRepository extends JpaRepository<ToxicologicalExam, UUID> {
}