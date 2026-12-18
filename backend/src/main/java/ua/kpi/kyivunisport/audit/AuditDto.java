package ua.kpi.kyivunisport.audit;

import java.time.Instant;

public record AuditDto(Long id, String actor, String action, String entityType, Long entityId,
                       String details, Instant createdAt) {
    public static AuditDto from(AuditLog a) {
        return new AuditDto(a.getId(), a.getActor(), a.getAction(), a.getEntityType(), a.getEntityId(),
                a.getDetails(), a.getCreatedAt());
    }
}
