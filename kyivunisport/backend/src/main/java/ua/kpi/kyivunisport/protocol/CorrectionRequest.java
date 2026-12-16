package ua.kpi.kyivunisport.protocol;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Виправлення затвердженого протоколу організатором: причина обов'язкова, потрапляє в журнал аудиту. */
public record CorrectionRequest(@NotBlank String reason, @NotEmpty @Valid List<SetRequest> sets) {}
