package ua.kpi.kyivunisport.match;

import org.junit.jupiter.api.Test;
import ua.kpi.kyivunisport.registration.Team;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchDomainTest {
    private Match newMatch() {
        return new Match(1L, "GROUP", new Team("A", "КПІ", "T1"), new Team("B", "КНУ", "T2"),
                new Venue("Зал", "Київ"), LocalDateTime.of(2027, 3, 10, 9, 0));
    }

    @Test
    void matchCannotHaveMoreThanFiveSets() {
        Match match = newMatch();
        for (int i = 0; i < Match.MAX_SETS; i++) {
            match.addSet(25, 20);
        }
        assertThatThrownBy(() -> match.addSet(25, 20)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void onlyLockedProtocolCanBeReopened() {
        Match match = newMatch();
        match.addSet(25, 20);
        assertThatThrownBy(match::reopenForCorrection).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void reopenedProtocolIsEditableAgainAndOldSetsAreCleared() {
        Match match = newMatch();
        match.addSet(25, 20);
        match.lock();

        match.reopenForCorrection();

        assertThat(match.getStatus()).isEqualTo(MatchStatus.CORRECTED);
        assertThat(match.getSets()).isEmpty();
        match.addSet(10, 25);
        assertThat(match.getSets()).hasSize(1);
    }

    @Test
    void lockedMatchCannotBeLockedTwice() {
        Match match = newMatch();
        match.lock();
        assertThatThrownBy(match::lock).isInstanceOf(IllegalStateException.class);
    }
}
