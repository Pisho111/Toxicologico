package br.com.occupational.exams.auth;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthAuditService {

    private final AuthAuditEventRepository repository;

    public AuthAuditService(AuthAuditEventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(AuthAuditEventType type, UserEntity actor, UserEntity target) {
        repository.save(new AuthAuditEventEntity(type, actor, target));
    }

    @Transactional
    public void recordDetails(AuthAuditEventType type, UserEntity actor, String details) {
        repository.save(new AuthAuditEventEntity(type, actor, null, details));
    }

    @Transactional(readOnly = true)
    public Page<AuthAuditEventEntity> list(Pageable pageable) {
        return repository.findAllByOrderByOccurredAtDesc(pageable);
    }
}