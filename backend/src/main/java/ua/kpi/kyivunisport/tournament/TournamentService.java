package ua.kpi.kyivunisport.tournament;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** FR-02: створення та перегляд турнірів. */
@Service
public class TournamentService {
    /** Поки що єдиний підтримуваний регламент: волейбол (див. VolleyballScoringPolicy). */
    private static final String DEFAULT_POLICY = "VOLLEYBALL";

    private final TournamentRepository repository;

    public TournamentService(TournamentRepository repository) { this.repository = repository; }

    @Transactional
    public TournamentDto create(CreateTournamentRequest request) {
        if (request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("Дата завершення раніше за дату початку");
        }
        Tournament saved = repository.save(new Tournament(
                request.name(), request.sport(), request.startDate(), request.endDate(), DEFAULT_POLICY));
        return TournamentDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<TournamentDto> list() {
        return repository.findAll().stream().map(TournamentDto::from).toList();
    }
}
