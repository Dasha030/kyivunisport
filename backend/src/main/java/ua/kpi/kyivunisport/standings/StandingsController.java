package ua.kpi.kyivunisport.standings;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class StandingsController {
    private final StandingsService service;

    public StandingsController(StandingsService service) { this.service = service; }

    @GetMapping("/api/public/standings/{tournamentId}")
    public List<StandingRowDto> table(@PathVariable Long tournamentId) {
        return service.table(tournamentId);
    }
}
