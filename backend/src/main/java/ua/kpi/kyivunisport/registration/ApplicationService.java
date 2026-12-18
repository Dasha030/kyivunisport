package ua.kpi.kyivunisport.registration;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.registration.RegistrationDtos.ApplicationDto;
import ua.kpi.kyivunisport.registration.RegistrationDtos.CreateApplicationRequest;
import ua.kpi.kyivunisport.tournament.TournamentRepository;

import java.util.List;

/** Сценарії подання та модерації заявок. Бізнес-правила живуть у TeamApplication, тут лише оркестрація. */
@Service
public class ApplicationService {
    private final TeamApplicationRepository applications;
    private final PlayerRepository players;
    private final TeamRepository teams;
    private final TournamentRepository tournaments;

    public ApplicationService(TeamApplicationRepository applications, PlayerRepository players,
                              TeamRepository teams, TournamentRepository tournaments) {
        this.applications = applications;
        this.players = players;
        this.teams = teams;
        this.tournaments = tournaments;
    }

    @Transactional
    public ApplicationDto create(CreateApplicationRequest r) {
        Team team = teams.findById(r.teamId())
                .orElseThrow(() -> new IllegalArgumentException("Команду не знайдено: " + r.teamId()));
        if (!tournaments.existsById(r.tournamentId())) {
            throw new IllegalArgumentException("Турнір не знайдено: " + r.tournamentId());
        }
        if (applications.existsByTeamIdAndTournamentId(r.teamId(), r.tournamentId())) {
            throw new IllegalStateException("Заявку цієї команди на турнір уже створено");
        }
        return ApplicationDto.from(applications.save(new TeamApplication(team, r.tournamentId())));
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> listForTeam(Long teamId) {
        return applications.findByTeamId(teamId).stream().map(ApplicationDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> list() {
        return applications.findAll().stream().map(ApplicationDto::from).toList();
    }

    @Transactional
    public ApplicationDto submit(Long applicationId) {
        TeamApplication app = load(applicationId);
        app.submit(players.countByTeamId(app.getTeam().getId()));
        return ApplicationDto.from(app);
    }

    /** Мандатна комісія: схвалити можна лише заявку, де в усіх гравців підтверджено медичний допуск. */
    @Transactional
    public ApplicationDto approve(Long applicationId) {
        TeamApplication app = load(applicationId);
        boolean allCleared = players.findByTeamId(app.getTeam().getId()).stream().allMatch(Player::isMedicalCleared);
        if (!allCleared) {
            throw new IllegalStateException("Не в усіх гравців підтверджено медичний допуск");
        }
        app.approve();
        return ApplicationDto.from(app);
    }

    @Transactional
    public ApplicationDto returnForRevision(Long applicationId, String comment) {
        TeamApplication app = load(applicationId);
        app.returnForRevision(comment);
        return ApplicationDto.from(app);
    }

    private TeamApplication load(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заявку не знайдено: " + id));
    }
}
