package ua.kpi.kyivunisport.scheduling;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.match.MatchDto;
import ua.kpi.kyivunisport.registration.RegistrationDtos;

import java.time.LocalDate;
import java.util.List;

@RestController
public class SchedulingController {
    private final SchedulingService service;

    public SchedulingController(SchedulingService service) { this.service = service; }

    /** FR-09: фільтри за турніром, стадією, університетом і діапазоном дат. */
    @GetMapping("/api/public/matches")
    public List<MatchDto> search(@RequestParam(required = false) Long tournamentId,
                                 @RequestParam(required = false) String stage,
                                 @RequestParam(required = false) String university,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.search(tournamentId, stage, university, from, to);
    }

    @GetMapping("/api/public/tournaments/{tournamentId}/teams")
    public List<RegistrationDtos.TeamDto> approvedTeams(@PathVariable Long tournamentId) {
        return service.approvedTeams(tournamentId);
    }

    /** Розклад формує організатор або суддя-секретар (турнірний стіл). */
    @PostMapping("/api/matches")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public MatchDto schedule(@Valid @RequestBody ScheduleMatchRequest request) {
        return service.schedule(request);
    }
}
