package ua.kpi.kyivunisport.registration;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeamApplicationTest {
    private TeamApplication newApplication() {
        return new TeamApplication(new Team("Збірна КПІ", "КПІ ім. Ігоря Сікорського", "Тренер"), 1L);
    }

    @Test
    void submitRequiresBetween8And16Players() {
        TeamApplication app = newApplication();
        assertThatThrownBy(() -> app.submit(7)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> app.submit(17)).isInstanceOf(IllegalArgumentException.class);
        app.submit(8);
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
    }

    @Test
    void cannotApproveBeforeSubmit() {
        assertThatThrownBy(() -> newApplication().approve()).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void returnedApplicationCanBeResubmitted() {
        TeamApplication app = newApplication();
        app.submit(10);
        app.returnForRevision("Немає медичного допуску");
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.RETURNED);
        assertThat(app.getModeratorComment()).isEqualTo("Немає медичного допуску");
        app.submit(10);
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
    }

    @Test
    void approvedApplicationCannotBeSubmittedAgain() {
        TeamApplication app = newApplication();
        app.submit(12);
        app.approve();
        assertThatThrownBy(() -> app.submit(12)).isInstanceOf(IllegalStateException.class);
    }
}
