package ua.kpi.kyivunisport.registration;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    long countByTeamId(Long teamId);
    List<Player> findByTeamId(Long teamId);
}
