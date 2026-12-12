package ua.kpi.kyivunisport.standings;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * FR-08: перерахунок турнірної таблиці. Залежить від абстракції ScoringPolicy (DIP),
 * а не від конкретного виду спорту. TODO (Спринт 2): кеш Caffeine з інвалідацією після затвердження протоколу.
 */
@Service
public class StandingsService {
    private final StandingRowRepository rows;
    private final ScoringPolicyRegistry policies;

    public StandingsService(StandingRowRepository rows, ScoringPolicyRegistry policies) {
        this.rows = rows;
        this.policies = policies;
    }

    /** Викликається в одній транзакції із затвердженням протоколу. */
    @Transactional
    public void applyResult(Long tournamentId, Long homeTeamId, Long awayTeamId,
                            MatchScore score, String policyCode) {
        ScoringPolicy policy = policies.get(policyCode);
        update(tournamentId, homeTeamId, score.homeSets(), score.awaySets(),
                policy.pointsFor(score.homeSets(), score.awaySets()));
        update(tournamentId, awayTeamId, score.awaySets(), score.homeSets(),
                policy.pointsFor(score.awaySets(), score.homeSets()));
    }

    @Transactional(readOnly = true)
    public List<StandingRowDto> table(Long tournamentId) {
        return rows.findByTournamentId(tournamentId).stream()
                .sorted(Comparator.comparingInt(StandingRow::getPoints)
                        .thenComparingInt(StandingRow::setDifference).reversed())
                .map(StandingRowDto::from)
                .toList();
    }

    private void update(Long tournamentId, Long teamId, int setsFor, int setsAgainst, int points) {
        StandingRow row = rows.findByTournamentIdAndTeamId(tournamentId, teamId)
                .orElseGet(() -> new StandingRow(tournamentId, teamId));
        row.apply(setsFor, setsAgainst, points);
        rows.save(row);
    }
}
