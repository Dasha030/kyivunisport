package ua.kpi.kyivunisport.standings;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatchScoreTest {
    @ParameterizedTest
    @CsvSource({"3,0", "3,1", "3,2", "0,3", "1,3", "2,3"})
    void validFinalScoresAreAccepted(int home, int away) {
        assertThatCode(() -> new MatchScore(home, away)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({"2,2", "3,3", "4,0", "0,0", "1,1", "-1,3"})
    void impossibleFinalScoresAreRejected(int home, int away) {
        assertThatThrownBy(() -> new MatchScore(home, away)).isInstanceOf(IllegalArgumentException.class);
    }
}
