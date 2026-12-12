package ua.kpi.kyivunisport.scheduling;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.match.MatchDto;

import java.util.List;

@RestController
public class SchedulingController {
    private final SchedulingService service;

    public SchedulingController(SchedulingService service) { this.service = service; }

    @GetMapping("/api/public/matches")
    public List<MatchDto> list() { return service.list(); }

    @PostMapping("/api/matches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public MatchDto schedule(@Valid @RequestBody ScheduleMatchRequest request) {
        return service.schedule(request);
    }
}
