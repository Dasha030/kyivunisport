package ua.kpi.kyivunisport.audit;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditController {
    private final AuditService service;

    public AuditController(AuditService service) { this.service = service; }

    /** Журнал змін видно лише організатору. */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuditDto> list() { return service.list(); }
}
