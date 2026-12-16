package ua.kpi.kyivunisport.registration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeamApplicationRepository extends JpaRepository<TeamApplication, Long> {
    List<TeamApplication> findByTournamentIdAndStatus(Long tournamentId, ApplicationStatus status);
    boolean existsByTeamIdAndTournamentId(Long teamId, Long tournamentId);
    boolean existsByTeamIdAndTournamentIdAndStatus(Long teamId, Long tournamentId, ApplicationStatus status);
}
