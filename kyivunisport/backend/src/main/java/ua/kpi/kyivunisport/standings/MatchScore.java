package ua.kpi.kyivunisport.standings;

import java.util.List;

/** Підсумковий рахунок матчу за сетами. Переможець має рівно 3 виграні сети. */
public record MatchScore(int homeSets, int awaySets) {
    public MatchScore {
        boolean homeWins = homeSets == 3 && awaySets >= 0 && awaySets <= 2;
        boolean awayWins = awaySets == 3 && homeSets >= 0 && homeSets <= 2;
        if (!homeWins && !awayWins) {
            throw new IllegalArgumentException("Некоректний рахунок за сетами: " + homeSets + ":" + awaySets);
        }
    }

    /** @param setPoints список пар {очки господарів, очки гостей} по партіях */
    public static MatchScore fromSetPoints(List<int[]> setPoints) {
        int home = 0;
        int away = 0;
        for (int[] s : setPoints) {
            if (s[0] > s[1]) home++;
            else if (s[1] > s[0]) away++;
            else throw new IllegalArgumentException("У партії не може бути нічиєї");
        }
        return new MatchScore(home, away);
    }
}
