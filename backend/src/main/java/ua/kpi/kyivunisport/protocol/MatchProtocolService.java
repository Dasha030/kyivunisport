package ua.kpi.kyivunisport.protocol;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.audit.AuditService;
import ua.kpi.kyivunisport.match.Match;
import ua.kpi.kyivunisport.match.MatchDto;
import ua.kpi.kyivunisport.match.MatchRepository;
import ua.kpi.kyivunisport.match.MatchStatus;
import ua.kpi.kyivunisport.standings.FinishedMatch;
import ua.kpi.kyivunisport.standings.MatchScore;
import ua.kpi.kyivunisport.standings.StandingsChangedEvent;
import ua.kpi.kyivunisport.standings.StandingsService;
import ua.kpi.kyivunisport.tournament.Tournament;
import ua.kpi.kyivunisport.tournament.TournamentRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * FR-07, FR-08, CON-03: ведення електронного протоколу. Затвердження, перерахунок таблиці
 * та блокування виконуються в одній транзакції (діаграма послідовностей з ЛР2).
 */
@Service
public class MatchProtocolService {
    private final MatchRepository matches;
    private final TournamentRepository tournaments;
    private final StandingsService standings;
    private final AuditService audit;
    private final ApplicationEventPublisher events;

    public MatchProtocolService(MatchRepository matches, TournamentRepository tournaments,
                                StandingsService standings, AuditService audit, ApplicationEventPublisher events) {
        this.matches = matches;
        this.tournaments = tournaments;
        this.standings = standings;
        this.audit = audit;
        this.events = events;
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
        scoreOf(match);   // валідація рахунку до блокування
        match.lock();
        matches.save(match);
        rebuildStandings(match.getTournamentId());
        events.publishEvent(new StandingsChangedEvent(match.getTournamentId()));
        return MatchDto.from(match);
    }

    /** CON-03: єдиний спосіб змінити затверджений протокол; лише організатор, із записом в аудит. */
    @Transactional
    public MatchDto correct(Long matchId, String actor, String reason, List<SetRequest> newSets) {
        Match match = load(matchId);
        String before = describe(match);
        match.reopenForCorrection();
        newSets.forEach(s -> match.addSet(s.homePoints(), s.awayPoints()));
        scoreOf(match);
        match.lock();
        matches.save(match);
        rebuildStandings(match.getTournamentId());
        audit.record(actor, "PROTOCOL_CORRECTED", "Match", matchId,
                reason + " | було: " + before + " | стало: " + describe(match));
        events.publishEvent(new StandingsChangedEvent(match.getTournamentId()));
        return MatchDto.from(match);
    }

    /** Повний перерахунок таблиці з усіх затверджених матчів турніру (наприклад, після змін у даних). */
    @Transactional
    public void recalculate(Long tournamentId) {
        if (!tournaments.existsById(tournamentId)) {
            throw new IllegalArgumentException("Турнір не знайдено: " + tournamentId);
        }
        rebuildStandings(tournamentId);
        events.publishEvent(new StandingsChangedEvent(tournamentId));
    }

    private void rebuildStandings(Long tournamentId) {
        Tournament tournament = tournaments.findById(tournamentId)
                .orElseThrow(() -> new IllegalStateException("Турнір матчу не знайдено"));
        List<FinishedMatch> finished = matches.findByTournamentIdAndStatus(tournamentId, MatchStatus.LOCKED).stream()
                .map(m -> new FinishedMatch(m.getHomeTeam().getId(), m.getAwayTeam().getId(), scoreOf(m)))
                .toList();
        standings.rebuild(tournamentId, tournament.getScoringPolicy(), finished);
    }

    private MatchScore scoreOf(Match match) {
        return MatchScore.fromSetPoints(match.getSets().stream()
                .map(s -> new int[]{s.getHomePoints(), s.getAwayPoints()})
                .toList());
    }

    private String describe(Match match) {
        return match.getSets().stream()
                .map(s -> s.getHomePoints() + ":" + s.getAwayPoints())
                .collect(Collectors.joining(", "));
    }

    private Match load(Long id) {
        return matches.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Матч не знайдено: " + id));
    }
}
