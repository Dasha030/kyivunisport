package ua.kpi.kyivunisport.tournament;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateTournamentRequest(
        @NotBlank String name,
        @NotBlank String sport,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate) {}
