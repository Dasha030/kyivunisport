package ua.kpi.kyivunisport.standings;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StandingRowRepository extends JpaRepository<StandingRow, Long> {
    List<StandingRow> findByTournamentId(Long tournamentId);
    Optional<StandingRow> findByTournamentIdAndTeamId(Long tournamentId, Long teamId);
}
