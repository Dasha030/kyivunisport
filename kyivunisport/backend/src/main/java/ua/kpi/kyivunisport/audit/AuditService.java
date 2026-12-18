package ua.kpi.kyivunisport.audit;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CON-03: журнал аудиту виправлень затверджених протоколів. */
@Service
public class AuditService {
    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) { this.repository = repository; }

    public void record(String actor, String action, String entityType, Long entityId, String details) {
        repository.save(new AuditLog(actor, action, entityType, entityId, details));
    }

    @Transactional(readOnly = true)
    public List<AuditDto> list() {
        return repository.findAllByOrderByCreatedAtDesc().stream().map(AuditDto::from).toList();
    }
}
