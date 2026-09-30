package br.com.occupational.exams.examination.respiratorfittest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RespiratorFitTestRepository extends JpaRepository<RespiratorFitTest, UUID> {
}