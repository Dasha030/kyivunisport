package ua.kpi.kyivunisport.standings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ua.kpi.kyivunisport.registration.Team;
import ua.kpi.kyivunisport.registration.TeamRepository;

import java.util.List;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StandingsServiceTest {
    @Mock StandingRowRepository rows;
    @Mock TeamRepository teams;
    @Captor ArgumentCaptor<Iterable<StandingRow>> saved;

    private final ScoringPolicyRegistry registry = new ScoringPolicyRegistry(List.of(new VolleyballScoringPolicy()));

    private StandingsService service() {
        return new StandingsService(rows, registry, teams);
    }

    private Team team(long id, String name) {
        Team t = new Team(name, name + " університет", "Тренер");
        ReflectionTestUtils.setField(t, "id", id);
        return t;
    }

    @Test
    void rebuildAwardsPointsToBothTeamsAccordingToRegulation() {
        when(rows.findByTournamentId(1L)).thenReturn(List.of());

        service().rebuild(1L, "VOLLEYBALL", List.of(new FinishedMatch(10L, 20L, new MatchScore(3, 1))));

        verify(rows).saveAll(saved.capture());
        List<StandingRow> result = StreamSupport.stream(saved.getValue().spliterator(), false).toList();
        StandingRow winner = result.stream().filter(r -> r.getTeamId() == 10L).findFirst().orElseThrow();
        StandingRow loser = result.stream().filter(r -> r.getTeamId() == 20L).findFirst().orElseThrow();
        assertThat(winner.getPoints()).isEqualTo(3);
        assertThat(winner.getWins()).isEqualTo(1);
        assertThat(winner.getSetsWon()).isEqualTo(3);
        assertThat(loser.getPoints()).isZero();
        assertThat(loser.getLosses()).isEqualTo(1);
        assertThat(loser.getSetsLost()).isEqualTo(3);
    }

    @Test
    void rebuildResetsOldValuesSoCorrectionsDoNotDoubleCount() {
        StandingRow old = new StandingRow(1L, 10L);
        old.apply(3, 0, 3);
        when(rows.findByTournamentId(1L)).thenReturn(List.of(old));

        service().rebuild(1L, "VOLLEYBALL", List.of());

        assertThat(old.getPoints()).isZero();
        assertThat(old.getPlayed()).isZero();
    }

    @Test
    void tableIsSortedByPointsThenSetDifference() {
        StandingRow leader = new StandingRow(1L, 2L);
        leader.apply(3, 0, 3);
        leader.apply(3, 0, 3);
        StandingRow betterDiff = new StandingRow(1L, 3L);
        betterDiff.apply(3, 0, 3);
        StandingRow worseDiff = new StandingRow(1L, 1L);
        worseDiff.apply(3, 2, 3);
        when(rows.findByTournamentId(1L)).thenReturn(List.of(worseDiff, betterDiff, leader));
        when(teams.findAllById(any())).thenReturn(List.of(team(1L, "Перша"), team(2L, "Друга"), team(3L, "Третя")));

        List<StandingRowDto> table = service().table(1L);

        assertThat(table).extracting(StandingRowDto::teamName).containsExactly("Друга", "Третя", "Перша");
    }

    @Test
    void unknownRegulationIsRejected() {
        assertThatThrownBy(() -> service().rebuild(1L, "CHESS", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
