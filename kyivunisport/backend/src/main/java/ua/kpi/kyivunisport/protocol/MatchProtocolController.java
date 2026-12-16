package ua.kpi.kyivunisport.protocol;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ua.kpi.kyivunisport.match.MatchDto;

@RestController
@RequestMapping("/api/matches/{matchId}")
public class MatchProtocolController {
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

    @PostMapping("/protocol/correct")
    @PreAuthorize("hasRole('ADMIN')")
    public MatchDto correct(@PathVariable Long matchId, @Valid @RequestBody CorrectionRequest request,
                            Authentication authentication) {
        return service.correct(matchId, authentication.getName(), request.reason(), request.sets());
    }
}
