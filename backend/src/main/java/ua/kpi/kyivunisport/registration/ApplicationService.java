package ua.kpi.kyivunisport.registration;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Сценарії подання та модерації заявок. Бізнес-правила живуть у TeamApplication, тут лише оркестрація. */
@Service
public class ApplicationService {
    private final TeamApplicationRepository applications;
    private final PlayerRepository players;

    public ApplicationService(TeamApplicationRepository applications, PlayerRepository players) {
        this.applications = applications;
        this.players = players;
    }

    @Transactional
    public ApplicationStatus submit(Long applicationId) {
        TeamApplication app = load(applicationId);
        app.submit(players.countByTeamId(app.getTeam().getId()));
        return app.getStatus();
    }

    @Transactional
    public ApplicationStatus approve(Long applicationId) {
        TeamApplication app = load(applicationId);
        app.approve();
        return app.getStatus();
    }

    @Transactional
    public ApplicationStatus returnForRevision(Long applicationId, String comment) {
        TeamApplication app = load(applicationId);
        app.returnForRevision(comment);
        return app.getStatus();
    }

    private TeamApplication load(Long id) {
        return applications.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Заявку не знайдено: " + id));
    }
}
