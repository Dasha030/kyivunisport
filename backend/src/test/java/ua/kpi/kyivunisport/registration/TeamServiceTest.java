package ua.kpi.kyivunisport.registration;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.kpi.kyivunisport.registration.RegistrationDtos.CreatePlayerRequest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {
    @Mock TeamRepository teams;
    @Mock PlayerRepository players;
    @Mock DocumentStorage storage;

    @Test
    void teamCannotHaveMoreThanSixteenPlayers() {
        when(teams.findById(1L)).thenReturn(Optional.of(new Team("Збірна", "КПІ", "Тренер")));
        when(players.countByTeamId(1L)).thenReturn(16L);

        TeamService service = new TeamService(teams, players, storage);

        assertThatThrownBy(() -> service.addPlayer(1L, new CreatePlayerRequest("Новий", "ФІОТ", "КВ-99", 17, "Ліберо")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void unknownTeamIsRejected() {
        when(teams.findById(404L)).thenReturn(Optional.empty());

        TeamService service = new TeamService(teams, players, storage);

        assertThatThrownBy(() -> service.addPlayer(404L, new CreatePlayerRequest("Новий", "ФІОТ", "КВ-99", 17, "Ліберо")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
