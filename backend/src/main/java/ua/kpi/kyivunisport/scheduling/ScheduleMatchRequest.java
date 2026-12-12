package ua.kpi.kyivunisport.scheduling;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ScheduleMatchRequest(
        @NotNull Long tournamentId,
        @NotBlank String stage,
        @NotNull Long homeTeamId,
        @NotNull Long awayTeamId,
        @NotNull Long venueId,
        @NotNull LocalDateTime startsAt) {}
