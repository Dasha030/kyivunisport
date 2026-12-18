package ua.kpi.kyivunisport.registration;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ua.kpi.kyivunisport.registration.RegistrationDtos.*;

import java.util.List;

@RestController
public class TeamController {
    private final TeamService service;

    public TeamController(TeamService service) { this.service = service; }

    @GetMapping("/api/public/teams")
    public List<TeamDto> teams() { return service.listTeams(); }

    @GetMapping("/api/public/teams/{teamId}/players")
    public List<PlayerPublicDto> publicPlayers(@PathVariable Long teamId) { return service.listPublicPlayers(teamId); }

    @PostMapping("/api/teams")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public TeamDto createTeam(@Valid @RequestBody CreateTeamRequest request) { return service.createTeam(request); }

    @GetMapping("/api/teams/{teamId}/players")
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public List<PlayerDto> players(@PathVariable Long teamId) { return service.listPlayers(teamId); }

    @PostMapping("/api/teams/{teamId}/players")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public PlayerDto addPlayer(@PathVariable Long teamId, @Valid @RequestBody CreatePlayerRequest request) {
        return service.addPlayer(teamId, request);
    }

    @PostMapping(value = "/api/players/{playerId}/documents", consumes = "multipart/form-data")
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public PlayerDto uploadDocuments(@PathVariable Long playerId,
                                     @RequestParam(value = "studentCard", required = false) MultipartFile studentCard,
                                     @RequestParam(value = "medicalCertificate", required = false) MultipartFile medical) {
        return service.uploadDocuments(playerId, studentCard, medical);
    }

    @PostMapping("/api/players/{playerId}/medical-clearance")
    @PreAuthorize("hasRole('ADMIN')")
    public PlayerDto confirmMedicalClearance(@PathVariable Long playerId) {
        return service.confirmMedicalClearance(playerId);
    }
}
