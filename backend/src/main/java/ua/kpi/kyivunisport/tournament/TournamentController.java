package ua.kpi.kyivunisport.tournament;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class TournamentController {
    private final TournamentService service;

    public TournamentController(TournamentService service) { this.service = service; }

    @GetMapping("/api/public/tournaments")
    public List<TournamentDto> list() { return service.list(); }

    @PostMapping("/api/tournaments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public TournamentDto create(@Valid @RequestBody CreateTournamentRequest request) {
        return service.create(request);
    }
}
