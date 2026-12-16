package ua.kpi.kyivunisport.registration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerTest {
    private final Team team = new Team("Збірна", "КПІ", "Тренер");

    @ParameterizedTest
    @ValueSource(ints = {0, -5, 100})
    void shirtNumberOutsideOneToNinetyNineIsRejected(int number) {
        assertThatThrownBy(() -> new Player(team, "Іваненко І.", "КВ-1", number))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 50, 99})
    void shirtNumberInsideRangeIsAccepted(int number) {
        assertThat(new Player(team, "Іваненко І.", "КВ-1", number).getShirtNumber()).isEqualTo(number);
    }

    @Test
    void medicalClearanceRequiresUploadedCertificate() {
        Player player = new Player(team, "Іваненко І.", "КВ-1", 7);
        assertThatThrownBy(player::confirmMedicalClearance).isInstanceOf(IllegalStateException.class);

        player.attachMedicalCertificate("medical/x.pdf");
        player.confirmMedicalClearance();
        assertThat(player.isMedicalCleared()).isTrue();
    }
}
