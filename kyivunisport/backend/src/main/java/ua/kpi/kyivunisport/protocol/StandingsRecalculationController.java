package ua.kpi.kyivunisport.protocol;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StandingsRecalculationController {
    private final MatchProtocolService service;

    public StandingsRecalculationController(MatchProtocolService service) { this.service = service; }

    @PostMapping("/api/tournaments/{tournamentId}/standings/recalculate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','REFEREE')")
    public void recalculate(@PathVariable Long tournamentId) {
        service.recalculate(tournamentId);
    }
}
