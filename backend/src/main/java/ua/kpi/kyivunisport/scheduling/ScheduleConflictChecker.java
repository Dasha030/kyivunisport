package ua.kpi.kyivunisport.scheduling;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/** Єдина відповідальність: перевірити, чи перетинаються два часові інтервали (FR-06). */
@Component
public class ScheduleConflictChecker {
    public boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }
}
