package ua.kpi.kyivunisport.standings;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ScoringPolicyRegistryTest {
    @Test
    void findsPolicyByCode() {
        ScoringPolicyRegistry registry = new ScoringPolicyRegistry(List.of(new VolleyballScoringPolicy()));
        assertThat(registry.get("VOLLEYBALL")).isInstanceOf(VolleyballScoringPolicy.class);
    }

    @Test
    void unknownCodeIsRejected() {
        ScoringPolicyRegistry registry = new ScoringPolicyRegistry(List.of(new VolleyballScoringPolicy()));
        assertThatThrownBy(() -> registry.get("BASKETBALL")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void newSportIsAddedWithoutChangingExistingCode() {
        ScoringPolicy custom = new ScoringPolicy() {
            @Override public String code() { return "CUSTOM"; }
            @Override public int pointsFor(int mySets, int opponentSets) { return mySets > opponentSets ? 2 : 0; }
        };
        ScoringPolicyRegistry registry = new ScoringPolicyRegistry(List.of(new VolleyballScoringPolicy(), custom));
        assertThat(registry.get("CUSTOM").pointsFor(3, 1)).isEqualTo(2);
    }
}
