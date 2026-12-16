package ua.kpi.kyivunisport.scheduling;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.match.*;
import ua.kpi.kyivunisport.registration.ApplicationStatus;
import ua.kpi.kyivunisport.registration.Team;
import ua.kpi.kyivunisport.registration.RegistrationDtos.TeamDto;
import ua.kpi.kyivunisport.registration.TeamApplicationRepository;
import ua.kpi.kyivunisport.registration.TeamRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** FR-06: календар із перевіркою зайнятості залу; FR-09: фільтрація розкладу. */
@Service
public class SchedulingService {
    static final Duration MATCH_DURATION = Duration.ofHours(2);
    private static final LocalDate EARLIEST = LocalDate.of(1970, 1, 1);
    private static final LocalDate LATEST = LocalDate.of(2999, 12, 31);

    private final MatchRepository matches;
    private final TeamRepository teams;
    private final VenueRepository venues;
    private final TeamApplicationRepository applications;
    private final ScheduleConflictChecker checker;

    public SchedulingService(MatchRepository matches, TeamRepository teams, VenueRepository venues,
                             TeamApplicationRepository applications, ScheduleConflictChecker checker) {
        this.matches = matches;
        this.teams = teams;
        this.venues = venues;
        this.applications = applications;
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
        requireApproved(home, r.tournamentId());
        requireApproved(away, r.tournamentId());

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

    /** Усі параметри необов'язкові; університет шукається серед обох команд матчу. */
    @Transactional(readOnly = true)
    public List<MatchDto> search(Long tournamentId, String stage, String university, LocalDate from, LocalDate to) {
        LocalDateTime start = (from == null ? EARLIEST : from).atStartOfDay();
        LocalDateTime end = (to == null ? LATEST : to).plusDays(1).atStartOfDay();
        return matches.findByStartsAtBetweenOrderByStartsAt(start, end).stream()
                .filter(m -> tournamentId == null || tournamentId.equals(m.getTournamentId()))
                .filter(m -> stage == null || stage.isBlank() || stage.equalsIgnoreCase(m.getStage()))
                .filter(m -> university == null || university.isBlank()
                        || university.equalsIgnoreCase(m.getHomeTeam().getUniversity())
                        || university.equalsIgnoreCase(m.getAwayTeam().getUniversity()))
                .map(MatchDto::from)
                .toList();
    }

    /** Команди, допущені до турніру: саме їх можна ставити в розклад. */
    @Transactional(readOnly = true)
    public List<TeamDto> approvedTeams(Long tournamentId) {
        return applications.findByTournamentIdAndStatus(tournamentId, ApplicationStatus.APPROVED).stream()
                .map(a -> TeamDto.from(a.getTeam()))
                .toList();
    }

    private void requireApproved(Team team, Long tournamentId) {
        if (!applications.existsByTeamIdAndTournamentIdAndStatus(team.getId(), tournamentId, ApplicationStatus.APPROVED)) {
            throw new IllegalStateException("Заявку команди «" + team.getName() + "» ще не допущено до турніру");
        }
    }
}
