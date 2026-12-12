package ua.kpi.kyivunisport.registration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {
    long countByTeamId(Long teamId);
}
