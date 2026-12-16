package ua.kpi.kyivunisport.match;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByVenueIdAndStartsAtBetween(Long venueId, LocalDateTime from, LocalDateTime to);
    List<Match> findByStartsAtBetweenOrderByStartsAt(LocalDateTime from, LocalDateTime to);
    List<Match> findByTournamentIdAndStatus(Long tournamentId, MatchStatus status);
}
