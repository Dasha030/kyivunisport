package ua.kpi.kyivunisport.standings;

/**
 * Патерн Strategy (Open/Closed): новий вид спорту додається новою реалізацією
 * без змін у StandingsService.
 */
public interface ScoringPolicy {
    /** Унікальний код регламенту, зберігається в Tournament.scoringPolicy. */
    String code();

    /** Турнірні очки команди, яка виграла mySets сетів, а суперник виграв opponentSets. */
    int pointsFor(int mySets, int opponentSets);
}
