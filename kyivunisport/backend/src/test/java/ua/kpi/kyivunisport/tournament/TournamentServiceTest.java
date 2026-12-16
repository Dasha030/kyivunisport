package ua.kpi.kyivunisport.tournament;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TournamentServiceTest {
    @Mock TournamentRepository repository;

    @Test
    void endDateBeforeStartDateIsRejected() {
        TournamentService service = new TournamentService(repository);
        CreateTournamentRequest bad = new CreateTournamentRequest(
                "Кубок", "Волейбол", LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 1));

        assertThatThrownBy(() -> service.create(bad)).isInstanceOf(IllegalArgumentException.class);
        verify(repository, never()).save(any(Tournament.class));
    }

    @Test
    void createdTournamentGetsVolleyballRegulation() {
        when(repository.save(any(Tournament.class))).thenAnswer(invocation -> invocation.getArgument(0));
        TournamentService service = new TournamentService(repository);

        TournamentDto dto = service.create(new CreateTournamentRequest(
                "Універсіада", "Волейбол", LocalDate.of(2027, 3, 1), LocalDate.of(2027, 3, 31)));

        ArgumentCaptor<Tournament> saved = ArgumentCaptor.forClass(Tournament.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getScoringPolicy()).isEqualTo("VOLLEYBALL");
        assertThat(dto.name()).isEqualTo("Універсіада");
    }
}
