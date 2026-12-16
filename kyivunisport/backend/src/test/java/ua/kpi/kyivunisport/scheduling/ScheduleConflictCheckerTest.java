package ua.kpi.kyivunisport.scheduling;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ScheduleConflictCheckerTest {
    private final ScheduleConflictChecker checker = new ScheduleConflictChecker();
    private final LocalDateTime nine = LocalDateTime.of(2027, 3, 10, 9, 0);

    @Test
    void overlappingIntervalsConflict() {
        assertThat(checker.overlaps(nine, nine.plusHours(2), nine.plusHours(1), nine.plusHours(3))).isTrue();
    }

    @Test
    void backToBackIntervalsDoNotConflict() {
        assertThat(checker.overlaps(nine, nine.plusHours(2), nine.plusHours(2), nine.plusHours(4))).isFalse();
    }
}
