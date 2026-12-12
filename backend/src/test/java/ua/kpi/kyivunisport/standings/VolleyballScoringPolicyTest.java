package ua.kpi.kyivunisport.standings;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VolleyballScoringPolicyTest {
    private final ScoringPolicy policy = new VolleyballScoringPolicy();

    @ParameterizedTest
    @CsvSource({"3,0,3", "3,1,3", "3,2,2", "2,3,1", "1,3,0", "0,3,0"})
    void awardsPointsAccordingToRegulation(int mine, int theirs, int expected) {
        assertThat(policy.pointsFor(mine, theirs)).isEqualTo(expected);
    }

    @Test
    void rejectsImpossibleScore() {
        assertThatThrownBy(() -> policy.pointsFor(2, 2)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void matchScoreIsBuiltFromSetPoints() {
        MatchScore score = MatchScore.fromSetPoints(
                List.of(new int[]{25, 20}, new int[]{20, 25}, new int[]{25, 18}, new int[]{25, 23}));
        assertThat(score).isEqualTo(new MatchScore(3, 1));
    }

    @Test
    void matchScoreRejectsUnfinishedMatch() {
        assertThatThrownBy(() -> MatchScore.fromSetPoints(List.of(new int[]{25, 20}, new int[]{25, 22})))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
