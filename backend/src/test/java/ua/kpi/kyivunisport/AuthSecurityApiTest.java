package ua.kpi.kyivunisport;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.kpi.kyivunisport.auth.Role;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Компонентні тести REST API: HTTP-коди, формат JSON, розмежування ролей (FR-01, FR-02, NFR-04). */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityApiTest extends ApiTestSupport {
    private static final String TOURNAMENT_BODY =
            "{\"name\":\"Кубок API\",\"sport\":\"Волейбол\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-31\"}";

    @Test
    void loginReturnsTokenAndRole() throws Exception {
        ensureUser("admin-login@test.local", Role.ADMIN);
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"email\":\"admin-login@test.local\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void wrongPasswordGivesUnauthorizedWithMessage() throws Exception {
        ensureUser("coach-login@test.local", Role.COACH);
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"email\":\"coach-login@test.local\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Невірна пошта або пароль"));
    }

    @Test
    void malformedEmailGivesBadRequest() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void publicEndpointsAreOpenForGuests() throws Exception {
        for (String path : new String[]{"/api/public/tournaments", "/api/public/matches",
                "/api/public/venues", "/api/public/teams"}) {
            mvc.perform(get(path)).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        }
    }

    @Test
    void publicMatchFiltersAreAccepted() throws Exception {
        mvc.perform(get("/api/public/matches?stage=PLAYOFF&university=КПІ&from=2027-01-01&to=2027-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void protectedEndpointsRequireToken() throws Exception {
        mvc.perform(post("/api/tournaments").contentType(JSON).content(TOURNAMENT_BODY))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokenIsTreatedAsAnonymous() throws Exception {
        mvc.perform(get("/api/applications").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void coachCannotCreateTournamentOrListApplications() throws Exception {
        String coach = bearer("coach-roles@test.local", Role.COACH);
        mvc.perform(post("/api/tournaments").header("Authorization", coach).contentType(JSON).content(TOURNAMENT_BODY))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/applications").header("Authorization", coach))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCreatesTournamentAndGuestsSeeIt() throws Exception {
        String admin = bearer("admin-tour@test.local", Role.ADMIN);
        mvc.perform(post("/api/tournaments").header("Authorization", admin).contentType(JSON).content(TOURNAMENT_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Кубок API"))
                .andExpect(jsonPath("$.sport").value("Волейбол"));
        mvc.perform(get("/api/public/tournaments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Кубок API')]").exists());
    }

    @Test
    void endDateBeforeStartDateGivesUnprocessableEntity() throws Exception {
        String admin = bearer("admin-dates@test.local", Role.ADMIN);
        mvc.perform(post("/api/tournaments").header("Authorization", admin).contentType(JSON)
                        .content("{\"name\":\"Погані дати\",\"sport\":\"Волейбол\",\"startDate\":\"2027-03-31\",\"endDate\":\"2027-03-01\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.message").value("Дата завершення раніше за дату початку"));
    }

    @Test
    void blankTournamentNameGivesBadRequest() throws Exception {
        String admin = bearer("admin-blank@test.local", Role.ADMIN);
        mvc.perform(post("/api/tournaments").header("Authorization", admin).contentType(JSON)
                        .content("{\"name\":\"\",\"sport\":\"Волейбол\",\"startDate\":\"2027-03-01\",\"endDate\":\"2027-03-31\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminRegistersUserAndDuplicateIsRejected() throws Exception {
        String admin = bearer("admin-users@test.local", Role.ADMIN);
        String body = "{\"email\":\"new-referee@test.local\",\"password\":\"password123\",\"role\":\"REFEREE\"}";
        mvc.perform(post("/api/users").header("Authorization", admin).contentType(JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("REFEREE"));
        mvc.perform(post("/api/users").header("Authorization", admin).contentType(JSON).content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shortPasswordIsRejectedOnRegistration() throws Exception {
        String admin = bearer("admin-short@test.local", Role.ADMIN);
        mvc.perform(post("/api/users").header("Authorization", admin).contentType(JSON)
                        .content("{\"email\":\"short@test.local\",\"password\":\"123\",\"role\":\"COACH\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void refereeMayScheduleMatchesButCoachMayNot() throws Exception {
        String body = "{\"tournamentId\":1,\"stage\":\"GROUP\",\"homeTeamId\":998,\"awayTeamId\":999,"
                + "\"venueId\":999,\"startsAt\":\"2027-03-10T10:00:00\"}";
        String coach = bearer("coach-sched@test.local", Role.COACH);
        String referee = bearer("ref-sched@test.local", Role.REFEREE);
        mvc.perform(post("/api/matches").header("Authorization", coach).contentType(JSON).content(body))
                .andExpect(status().isForbidden());
        // суддя проходить перевірку прав; далі сервіс відхиляє неіснуючий зал (422), а не 403
        mvc.perform(post("/api/matches").header("Authorization", referee).contentType(JSON).content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void standingsRecalculationIsForRefereeAndAdminOnly() throws Exception {
        String coach = bearer("coach-recalc@test.local", Role.COACH);
        String referee = bearer("ref-recalc@test.local", Role.REFEREE);
        mvc.perform(post("/api/tournaments/999999/standings/recalculate").header("Authorization", coach))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/tournaments/999999/standings/recalculate").header("Authorization", referee))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void auditLogIsVisibleOnlyToAdmin() throws Exception {
        String coach = bearer("coach-audit@test.local", Role.COACH);
        String admin = bearer("admin-audit@test.local", Role.ADMIN);
        mvc.perform(get("/api/audit").header("Authorization", coach)).andExpect(status().isForbidden());
        mvc.perform(get("/api/audit")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/audit").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void applicationsByTeamAreForCoachAndAdminOnly() throws Exception {
        String coach = bearer("coach-byteam@test.local", Role.COACH);
        String referee = bearer("ref-byteam@test.local", Role.REFEREE);
        mvc.perform(get("/api/applications/by-team/1").header("Authorization", referee))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/applications/by-team/1").header("Authorization", coach))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
