package ua.kpi.kyivunisport.registration;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.registration.RegistrationDtos.ApplicationDto;
import ua.kpi.kyivunisport.registration.RegistrationDtos.CreateApplicationRequest;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    public record ReturnRequest(@NotBlank String comment) {}

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public ApplicationDto create(@Valid @RequestBody CreateApplicationRequest request) {
        return service.create(request);
    }

    @GetMapping("/by-team/{teamId}")
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public List<ApplicationDto> byTeam(@PathVariable Long teamId) { return service.listForTeam(teamId); }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ApplicationDto> list() { return service.list(); }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public ApplicationDto submit(@PathVariable Long id) { return service.submit(id); }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ApplicationDto approve(@PathVariable Long id) { return service.approve(id); }

    @PostMapping("/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public ApplicationDto returnForRevision(@PathVariable Long id, @Valid @RequestBody ReturnRequest request) {
        return service.returnForRevision(id, request.comment());
    }
}
