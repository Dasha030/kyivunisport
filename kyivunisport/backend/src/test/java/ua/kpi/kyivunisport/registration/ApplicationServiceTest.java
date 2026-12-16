package ua.kpi.kyivunisport.registration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ua.kpi.kyivunisport.registration.RegistrationDtos.ApplicationDto;
import ua.kpi.kyivunisport.tournament.TournamentRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {
    @Mock TeamApplicationRepository applications;
    @Mock PlayerRepository players;
    @Mock TeamRepository teams;
    @Mock TournamentRepository tournaments;

    private Team team() {
        Team team = new Team("Збірна КПІ", "КПІ", "Тренер");
        ReflectionTestUtils.setField(team, "id", 5L);
        return team;
    }

    private TeamApplication submittedApplication(Team team) {
        TeamApplication app = new TeamApplication(team, 1L);
        app.submit(8);
        return app;
    }

    private Player player(Team team, boolean cleared) {
        Player p = new Player(team, "Гравець", "КВ-" + System.nanoTime(), 10);
        if (cleared) {
            p.attachMedicalCertificate("medical/x.pdf");
            p.confirmMedicalClearance();
        }
        return p;
    }

    @Test
    void approveIsBlockedWhenSomePlayerLacksMedicalClearance() {
        Team team = team();
        TeamApplication app = submittedApplication(team);
        when(applications.findById(1L)).thenReturn(Optional.of(app));
        when(players.findByTeamId(5L)).thenReturn(List.of(player(team, true), player(team, false)));

        ApplicationService service = new ApplicationService(applications, players, teams, tournaments);

        assertThatThrownBy(() -> service.approve(1L)).isInstanceOf(IllegalStateException.class);
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
    }

    @Test
    void approveSucceedsWhenAllPlayersAreCleared() {
        Team team = team();
        TeamApplication app = submittedApplication(team);
        when(applications.findById(1L)).thenReturn(Optional.of(app));
        when(players.findByTeamId(5L)).thenReturn(List.of(player(team, true), player(team, true)));

        ApplicationDto dto = new ApplicationService(applications, players, teams, tournaments).approve(1L);

        assertThat(dto.status()).isEqualTo(ApplicationStatus.APPROVED);
    }

    @Test
    void duplicateApplicationIsRejected() {
        when(teams.findById(5L)).thenReturn(Optional.of(team()));
        when(tournaments.existsById(1L)).thenReturn(true);
        when(applications.existsByTeamIdAndTournamentId(5L, 1L)).thenReturn(true);

        ApplicationService service = new ApplicationService(applications, players, teams, tournaments);

        assertThatThrownBy(() -> service.create(new RegistrationDtos.CreateApplicationRequest(5L, 1L)))
                .isInstanceOf(IllegalStateException.class);
    }
}
