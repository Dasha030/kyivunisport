package ua.kpi.kyivunisport;

import org.junit.jupiter.api.Test;
import ua.kpi.kyivunisport.match.Match;
import ua.kpi.kyivunisport.match.MatchStatus;
import ua.kpi.kyivunisport.match.Venue;
import ua.kpi.kyivunisport.registration.Team;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** CON-03: після блокування протоколу рахунок змінити не можна. */
class ProjectStructureSmokeTest {
    @Test
    void lockedMatchRejectsNewSets() {
        Match match = new Match(1L, "GROUP", new Team("A", "КПІ", "T1"), new Team("B", "КНУ", "T2"),
                new Venue("Спорткомплекс", "Київ"), LocalDateTime.of(2027, 3, 10, 9, 0));
        match.addSet(25, 20);
        assertThat(match.getStatus()).isEqualTo(MatchStatus.PROTOCOL_DRAFT);
        match.lock();
        assertThatThrownBy(() -> match.addSet(25, 10)).isInstanceOf(IllegalStateException.class);
    }
}
