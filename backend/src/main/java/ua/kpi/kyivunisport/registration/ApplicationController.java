package ua.kpi.kyivunisport.registration;

import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@Validated
public class ApplicationController {
    public record ReturnRequest(@NotBlank String comment) {}
    public record StatusResponse(ApplicationStatus status) {}

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) { this.service = service; }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('COACH')")
    public StatusResponse submit(@PathVariable Long id) {
        return new StatusResponse(service.submit(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public StatusResponse approve(@PathVariable Long id) {
        return new StatusResponse(service.approve(id));
    }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public StatusResponse returnForRevision(@PathVariable Long id,
                                            @jakarta.validation.Valid @RequestBody ReturnRequest request) {
        return new StatusResponse(service.returnForRevision(id, request.comment()));
    }
}
