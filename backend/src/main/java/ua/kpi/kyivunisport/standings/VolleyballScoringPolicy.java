package ua.kpi.kyivunisport.standings;

import org.springframework.stereotype.Component;

/** Регламент із FR-08: 3:0 і 3:1 → 3 очки, 3:2 → 2, 2:3 → 1, 1:3 і 0:3 → 0. */
@Component
public class VolleyballScoringPolicy implements ScoringPolicy {
    @Override
    public String code() { return "VOLLEYBALL"; }

    @Override
    public int pointsFor(int mySets, int opponentSets) {
        if (mySets == 3 && opponentSets >= 0 && opponentSets <= 2) {
            return opponentSets == 2 ? 2 : 3;
        }
        if (opponentSets == 3 && mySets >= 0 && mySets <= 2) {
            return mySets == 2 ? 1 : 0;
        }
        throw new IllegalArgumentException("Некоректний рахунок за сетами: " + mySets + ":" + opponentSets);
    }
}
