package ua.kpi.kyivunisport.protocol;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.match.Match;
import ua.kpi.kyivunisport.match.MatchDto;
import ua.kpi.kyivunisport.match.MatchRepository;
import ua.kpi.kyivunisport.standings.MatchScore;
import ua.kpi.kyivunisport.standings.StandingsService;
import ua.kpi.kyivunisport.tournament.Tournament;
import ua.kpi.kyivunisport.tournament.TournamentRepository;

import java.util.List;

/**
 * FR-07, CON-03: ведення електронного протоколу. Затвердження, перерахунок таблиці
 * та блокування протоколу виконуються в одній транзакції (діаграма послідовностей з ЛР2).
 * TODO (Спринт 2): виправлення затвердженого протоколу організатором із записом у AuditService.
 */
@Service
public class MatchProtocolService {
    private final MatchRepository matches;
    private final TournamentRepository tournaments;
    private final StandingsService standings;

    public MatchProtocolService(MatchRepository matches, TournamentRepository tournaments,
                                StandingsService standings) {
        this.matches = matches;
        this.tournaments = tournaments;
        this.standings = standings;
    }

    @Transactional
    public MatchDto recordSet(Long matchId, int homePoints, int awayPoints) {
        Match match = load(matchId);
        match.addSet(homePoints, awayPoints);
        return MatchDto.from(matches.save(match));
    }

    @Transactional
    public MatchDto approve(Long matchId) {
        Match match = load(matchId);
        if (match.isLocked()) {
            throw new IllegalStateException("Протокол уже затверджено");
        }
        List<int[]> setPoints = match.getSets().stream()
                .map(s -> new int[]{s.getHomePoints(), s.getAwayPoints()})
                .toList();
        MatchScore score = MatchScore.fromSetPoints(setPoints);
        Tournament tournament = tournaments.findById(match.getTournamentId())
                .orElseThrow(() -> new IllegalStateException("Турнір матчу не знайдено"));
        standings.applyResult(match.getTournamentId(), match.getHomeTeam().getId(),
                match.getAwayTeam().getId(), score, tournament.getScoringPolicy());
        match.lock();
        return MatchDto.from(matches.save(match));
    }

    private Match load(Long id) {
        return matches.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Матч не знайдено: " + id));
    }
}
