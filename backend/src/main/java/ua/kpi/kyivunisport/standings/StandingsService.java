package ua.kpi.kyivunisport.standings;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.registration.Team;
import ua.kpi.kyivunisport.registration.TeamRepository;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * FR-08: перерахунок турнірної таблиці. Залежить від абстракції ScoringPolicy (DIP),
 * а не від конкретного виду спорту. Таблиця перераховується з усіх затверджених матчів,
 * тому виправлення протоколу (CON-03) не потребує окремої логіки «відкату» очок.
 */
@Service
public class StandingsService {
    public static final String CACHE = "standings";

    private final StandingRowRepository rows;
    private final ScoringPolicyRegistry policies;
    private final TeamRepository teams;

    public StandingsService(StandingRowRepository rows, ScoringPolicyRegistry policies, TeamRepository teams) {
        this.rows = rows;
        this.policies = policies;
        this.teams = teams;
    }

    /** Викликається в одній транзакції із затвердженням протоколу. */
    @Transactional
    public void rebuild(Long tournamentId, String policyCode, List<FinishedMatch> finished) {
        ScoringPolicy policy = policies.get(policyCode);
        Map<Long, StandingRow> byTeam = new HashMap<>();
        for (StandingRow row : rows.findByTournamentId(tournamentId)) {
            row.reset();
            byTeam.put(row.getTeamId(), row);
        }
        for (FinishedMatch f : finished) {
            int home = f.score().homeSets();
            int away = f.score().awaySets();
            row(byTeam, tournamentId, f.homeTeamId()).apply(home, away, policy.pointsFor(home, away));
            row(byTeam, tournamentId, f.awayTeamId()).apply(away, home, policy.pointsFor(away, home));
        }
        rows.saveAll(byTeam.values());
    }

    /** Публічна таблиця: найшвидший шлях читання, результат кешується (NFR-01). */
    @Cacheable(cacheNames = CACHE, key = "#tournamentId")
    @Transactional(readOnly = true)
    public List<StandingRowDto> table(Long tournamentId) {
        List<StandingRow> list = rows.findByTournamentId(tournamentId);
        Map<Long, String> names = teams.findAllById(list.stream().map(StandingRow::getTeamId).toList()).stream()
                .collect(Collectors.toMap(Team::getId, Team::getName, (a, b) -> a, HashMap::new));
        return list.stream()
                .sorted(Comparator.comparingInt(StandingRow::getPoints)
                        .thenComparingInt(StandingRow::setDifference).reversed())
                .map(r -> StandingRowDto.from(r, names.getOrDefault(r.getTeamId(), "Команда #" + r.getTeamId())))
                .toList();
    }

    private StandingRow row(Map<Long, StandingRow> byTeam, Long tournamentId, Long teamId) {
        return byTeam.computeIfAbsent(teamId, id -> new StandingRow(tournamentId, id));
    }
}
