package ua.kpi.kyivunisport;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.kpi.kyivunisport.audit.AuditLogRepository;
import ua.kpi.kyivunisport.match.MatchDto;
import ua.kpi.kyivunisport.match.MatchStatus;
import ua.kpi.kyivunisport.match.Venue;
import ua.kpi.kyivunisport.match.VenueRepository;
import ua.kpi.kyivunisport.protocol.MatchProtocolService;
import ua.kpi.kyivunisport.protocol.SetRequest;
import ua.kpi.kyivunisport.registration.*;
import ua.kpi.kyivunisport.registration.RegistrationDtos.ApplicationDto;
import ua.kpi.kyivunisport.registration.RegistrationDtos.CreateApplicationRequest;
import ua.kpi.kyivunisport.reporting.ReportGenerator;
import ua.kpi.kyivunisport.scheduling.ScheduleMatchRequest;
import ua.kpi.kyivunisport.scheduling.SchedulingService;
import ua.kpi.kyivunisport.standings.StandingRowDto;
import ua.kpi.kyivunisport.standings.StandingsService;
import ua.kpi.kyivunisport.tournament.CreateTournamentRequest;
import ua.kpi.kyivunisport.tournament.TournamentDto;
import ua.kpi.kyivunisport.tournament.TournamentService;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Інтеграційний тест: модулі працюють разом на реальному контексті Spring і БД H2.
 * Перевіряє наскрізний сценарій: турнір → заявки → допуск → розклад → протокол → таблиця → виправлення → PDF.
 */
@SpringBootTest
@ActiveProfiles("test")
class IntegrationFlowTest {
    @Autowired TournamentService tournaments;
    @Autowired TeamRepository teams;
    @Autowired PlayerRepository players;
    @Autowired VenueRepository venues;
    @Autowired ApplicationService applications;
    @Autowired SchedulingService scheduling;
    @Autowired MatchProtocolService protocol;
    @Autowired StandingsService standings;
    @Autowired ReportGenerator reports;
    @Autowired AuditLogRepository audit;

    @Test
    void fullTournamentFlow() {
        TournamentDto tournament = tournaments.create(new CreateTournamentRequest(
                "Універсіада 2027", "Волейбол", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31)));
        Team kpi = approvedTeam("КПІ", tournament.id());
        Team knu = approvedTeam("КНУ", tournament.id());
        Venue venue = venues.save(new Venue("Спорткомплекс КПІ", "Київ"));

        // FR-06: розклад і конфлікт залу
        LocalDateTime start = LocalDateTime.of(2027, 3, 10, 10, 0);
        MatchDto match = scheduling.schedule(
                new ScheduleMatchRequest(tournament.id(), "GROUP", kpi.getId(), knu.getId(), venue.getId(), start));
        assertThatThrownBy(() -> scheduling.schedule(new ScheduleMatchRequest(
                tournament.id(), "GROUP", knu.getId(), kpi.getId(), venue.getId(), start.plusHours(1))))
                .isInstanceOf(IllegalStateException.class);
        assertThat(scheduling.search(tournament.id(), "GROUP", "КПІ університет", null, null)).hasSize(1);
        assertThat(scheduling.search(tournament.id(), "PLAYOFF", null, null, null)).isEmpty();

        // FR-07, FR-08: протокол 3:1 → 3 і 0 очок
        protocol.recordSet(match.id(), 25, 20);
        protocol.recordSet(match.id(), 25, 22);
        protocol.recordSet(match.id(), 18, 25);
        protocol.recordSet(match.id(), 25, 19);
        assertThat(protocol.approve(match.id()).status()).isEqualTo(MatchStatus.LOCKED);
        List<StandingRowDto> table = standings.table(tournament.id());
        assertThat(table).hasSize(2);
        assertThat(table.get(0).teamName()).isEqualTo("КПІ");
        assertThat(table.get(0).points()).isEqualTo(3);
        assertThat(table.get(1).points()).isEqualTo(0);

        // CON-03: після затвердження редагування заблоковане
        assertThatThrownBy(() -> protocol.recordSet(match.id(), 25, 10)).isInstanceOf(IllegalStateException.class);

        long auditBefore = audit.count();

        // CON-03: виправлення організатором → 0:3, таблиця й кеш оновлюються, запис в аудиті
        protocol.correct(match.id(), "admin@kyivunisport.local", "Помилка секретаря",
                List.of(new SetRequest(20, 25), new SetRequest(21, 25), new SetRequest(18, 25)));
        List<StandingRowDto> corrected = standings.table(tournament.id());
        assertThat(corrected.get(0).teamName()).isEqualTo("КНУ");
        assertThat(corrected.get(0).points()).isEqualTo(3);
        assertThat(audit.count()).isEqualTo(auditBefore + 1);

        // FR-10: PDF
        byte[] pdf = reports.standingsPdf(tournament.id());
        assertThat(new String(pdf, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
        byte[] protocolPdf = reports.protocolPdf(match.id());
        assertThat(new String(protocolPdf, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }

    @Test
    void unapprovedTeamCannotBeScheduled() {
        TournamentDto tournament = tournaments.create(new CreateTournamentRequest(
                "Кубок", "Волейбол", LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 10)));
        Team a = teams.save(new Team("Без заявки А", "НАУ", "Тренер"));
        Team b = teams.save(new Team("Без заявки Б", "КНЕУ", "Тренер"));
        Venue venue = venues.save(new Venue("Зал НАУ", "Київ"));
        assertThatThrownBy(() -> scheduling.schedule(new ScheduleMatchRequest(tournament.id(), "GROUP",
                a.getId(), b.getId(), venue.getId(), LocalDateTime.of(2027, 4, 2, 10, 0))))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void applicationWithoutMedicalClearanceCannotBeApproved() {
        TournamentDto tournament = tournaments.create(new CreateTournamentRequest(
                "Кубок 2", "Волейбол", LocalDate.of(2027, 5, 1), LocalDate.of(2027, 5, 10)));
        Team team = teams.save(new Team("Команда без допусків", "НМУ", "Тренер"));
        for (int i = 1; i <= 8; i++) {
            players.save(new Player(team, "Гравець " + i, "НМУ-" + i, i));
        }
        ApplicationDto app = applications.create(new CreateApplicationRequest(team.getId(), tournament.id()));
        applications.submit(app.id());
        assertThatThrownBy(() -> applications.approve(app.id())).isInstanceOf(IllegalStateException.class);
    }

    private Team approvedTeam(String name, Long tournamentId) {
        Team team = teams.save(new Team(name, name + " університет", "Тренер " + name));
        for (int i = 1; i <= 8; i++) {
            Player p = new Player(team, name + " гравець " + i, name + "-" + i, i);
            p.attachMedicalCertificate("medical/test.pdf");
            p.confirmMedicalClearance();
            players.save(p);
        }
        ApplicationDto app = applications.create(new CreateApplicationRequest(team.getId(), tournamentId));
        applications.submit(app.id());
        applications.approve(app.id());
        return team;
    }
}
