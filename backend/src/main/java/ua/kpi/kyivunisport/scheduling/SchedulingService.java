package ua.kpi.kyivunisport.scheduling;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.match.*;
import ua.kpi.kyivunisport.registration.Team;
import ua.kpi.kyivunisport.registration.TeamRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** FR-06: формування календаря з перевіркою зайнятості залу. */
@Service
public class SchedulingService {
    static final Duration MATCH_DURATION = Duration.ofHours(2);

    private final MatchRepository matches;
    private final TeamRepository teams;
    private final VenueRepository venues;
    private final ScheduleConflictChecker checker;

    public SchedulingService(MatchRepository matches, TeamRepository teams,
                             VenueRepository venues, ScheduleConflictChecker checker) {
        this.matches = matches;
        this.teams = teams;
        this.venues = venues;
        this.checker = checker;
    }

    @Transactional
    public MatchDto schedule(ScheduleMatchRequest r) {
        if (r.homeTeamId().equals(r.awayTeamId())) {
            throw new IllegalArgumentException("Команда не може грати сама з собою");
        }
        Venue venue = venues.findById(r.venueId())
                .orElseThrow(() -> new IllegalArgumentException("Зал не знайдено"));
        Team home = teams.findById(r.homeTeamId())
                .orElseThrow(() -> new IllegalArgumentException("Домашню команду не знайдено"));
        Team away = teams.findById(r.awayTeamId())
                .orElseThrow(() -> new IllegalArgumentException("Гостьову команду не знайдено"));

        LocalDateTime start = r.startsAt();
        LocalDateTime end = start.plus(MATCH_DURATION);
        boolean busy = matches
                .findByVenueIdAndStartsAtBetween(venue.getId(), start.minus(MATCH_DURATION), end)
                .stream()
                .anyMatch(m -> checker.overlaps(m.getStartsAt(), m.getStartsAt().plus(MATCH_DURATION), start, end));
        if (busy) {
            throw new IllegalStateException("Зал зайнятий у цей час");
        }
        return MatchDto.from(matches.save(new Match(r.tournamentId(), r.stage(), home, away, venue, start)));
    }

    @Transactional(readOnly = true)
    public List<MatchDto> list() {
        return matches.findAll().stream().map(MatchDto::from).toList();
    }
}
