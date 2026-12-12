package ua.kpi.kyivunisport.protocol;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.match.MatchDto;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class MatchProtocolController {
    public record SetRequest(@Min(0) int homePoints, @Min(0) int awayPoints) {}

    private final MatchProtocolService service;

    public MatchProtocolController(MatchProtocolService service) { this.service = service; }

    @PostMapping("/sets")
    @PreAuthorize("hasRole('REFEREE')")
    public MatchDto addSet(@PathVariable Long matchId, @Valid @RequestBody SetRequest request) {
        return service.recordSet(matchId, request.homePoints(), request.awayPoints());
    }

    @PostMapping("/protocol/approve")
    @PreAuthorize("hasRole('REFEREE')")
    public MatchDto approve(@PathVariable Long matchId) {
        return service.approve(matchId);
    }
}
