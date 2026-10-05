package br.com.occupational.exams.auth;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthAuditEventRepository extends JpaRepository<AuthAuditEventEntity, Long> {

    Page<AuthAuditEventEntity> findAllByOrderByOccurredAtDesc(Pageable pageable);
}