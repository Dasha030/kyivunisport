package ua.kpi.kyivunisport.protocol;

import jakarta.validation.constraints.Min;

public record SetRequest(@Min(0) int homePoints, @Min(0) int awayPoints) {}
