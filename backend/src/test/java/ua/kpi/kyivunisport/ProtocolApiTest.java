package ua.kpi.kyivunisport;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import ua.kpi.kyivunisport.auth.Role;
import ua.kpi.kyivunisport.match.MatchDto;
import ua.kpi.kyivunisport.match.Venue;
import ua.kpi.kyivunisport.match.VenueRepository;
import ua.kpi.kyivunisport.registration.*;
import ua.kpi.kyivunisport.registration.RegistrationDtos.ApplicationDto;
import ua.kpi.kyivunisport.registration.RegistrationDtos.CreateApplicationRequest;
import ua.kpi.kyivunisport.scheduling.ScheduleMatchRequest;
import ua.kpi.kyivunisport.scheduling.SchedulingService;
import ua.kpi.kyivunisport.tournament.CreateTournamentRequest;
import ua.kpi.kyivunisport.tournament.TournamentDto;
import ua.kpi.kyivunisport.tournament.TournamentService;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Компонентний тест: ролі судді/організатора, протокол, блокування, виправлення, публічна таблиця й PDF через HTTP. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProtocolApiTest extends ApiTestSupport {
    @Autowired TournamentService tournaments;
    @Autowired TeamRepository teams;
    @Autowired PlayerRepository players;
    @Autowired VenueRepository venues;
    @Autowired ApplicationService applications;
    @Autowired SchedulingService scheduling;

    @Test
    void protocolLifecycleThroughRestApi() throws Exception {
        TournamentDto tournament = tournaments.create(new CreateTournamentRequest(
                "Протокол API", "Волейбол", LocalDate.of(2027, 6, 1), LocalDate.of(2027, 6, 30)));
        Team alpha = approvedTeam("Альфа", tournament.id());
        Team beta = approvedTeam("Бета", tournament.id());
        Venue venue = venues.save(new Venue("Зал API", "Київ"));
        MatchDto match = scheduling.schedule(new ScheduleMatchRequest(tournament.id(), "GROUP",
                alpha.getId(), beta.getId(), venue.getId(), LocalDateTime.of(2027, 6, 1, 10, 0)));

        String coach = bearer("coach-proto@test.local", Role.COACH);
        String referee = bearer("ref-proto@test.local", Role.REFEREE);
        String admin = bearer("admin-proto@test.local", Role.ADMIN);

        // тренер не може вносити рахунок
        mvc.perform(post("/api/matches/{id}/sets", match.id()).header("Authorization", coach)
                        .contentType(JSON).content("{\"homePoints\":25,\"awayPoints\":20}"))
                .andExpect(status().isForbidden());

        // суддя вносить три виграні партії господарів
        for (String set : new String[]{"{\"homePoints\":25,\"awayPoints\":20}",
                "{\"homePoints\":25,\"awayPoints\":22}", "{\"homePoints\":25,\"awayPoints\":18}"}) {
            mvc.perform(post("/api/matches/{id}/sets", match.id()).header("Authorization", referee)
                            .contentType(JSON).content(set))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("PROTOCOL_DRAFT"));
        }

        mvc.perform(post("/api/matches/{id}/protocol/approve", match.id()).header("Authorization", referee))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));

        // CON-03: після затвердження зміни заблоковано
        mvc.perform(post("/api/matches/{id}/sets", match.id()).header("Authorization", referee)
                        .contentType(JSON).content("{\"homePoints\":25,\"awayPoints\":10}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Протокол затверджено, редагування заблоковано"));

        // виправити може лише організатор
        String correction = "{\"reason\":\"Помилка секретаря\",\"sets\":["
                + "{\"homePoints\":10,\"awayPoints\":25},{\"homePoints\":11,\"awayPoints\":25},{\"homePoints\":12,\"awayPoints\":25}]}";
        mvc.perform(post("/api/matches/{id}/protocol/correct", match.id()).header("Authorization", referee)
                        .contentType(JSON).content(correction))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/matches/{id}/protocol/correct", match.id()).header("Authorization", admin)
                        .contentType(JSON).content(correction))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));

        // публічна таблиця без токена: після виправлення лідер Бета, 3 очки
        mvc.perform(get("/api/public/standings/{id}", tournament.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].teamName").value("Бета"))
                .andExpect(jsonPath("$[0].points").value(3))
                .andExpect(jsonPath("$[1].points").value(0));

        // PDF: таблиця публічна, протокол лише для автентифікованих
        mvc.perform(get("/api/public/reports/standings/{id}", tournament.id()))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PDF));
        mvc.perform(get("/api/reports/matches/{id}", match.id()))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/reports/matches/{id}", match.id()).header("Authorization", referee))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PDF));
    }

    @Test
    void schedulingTeamsWithoutApprovedApplicationIsConflict() throws Exception {
        TournamentDto tournament = tournaments.create(new CreateTournamentRequest(
                "Без допуску API", "Волейбол", LocalDate.of(2027, 7, 1), LocalDate.of(2027, 7, 30)));
        Team a = teams.save(new Team("Без заявки 1", "НАУ", "Тренер"));
        Team b = teams.save(new Team("Без заявки 2", "КНЕУ", "Тренер"));
        Venue venue = venues.save(new Venue("Зал без допуску", "Київ"));
        String admin = bearer("admin-sched@test.local", Role.ADMIN);

        String body = "{\"tournamentId\":" + tournament.id() + ",\"stage\":\"GROUP\",\"homeTeamId\":" + a.getId()
                + ",\"awayTeamId\":" + b.getId() + ",\"venueId\":" + venue.getId() + ",\"startsAt\":\"2027-07-02T10:00:00\"}";
        mvc.perform(post("/api/matches").header("Authorization", admin).contentType(JSON).content(body))
                .andExpect(status().isConflict());
    }

    private Team approvedTeam(String name, Long tournamentId) {
        Team team = teams.save(new Team(name, name + " університет", "Тренер " + name));
        for (int i = 1; i <= 8; i++) {
            Player p = new Player(team, name + " гравець " + i, name + "-api-" + i, i);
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
