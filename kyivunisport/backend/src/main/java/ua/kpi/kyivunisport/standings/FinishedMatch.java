package ua.kpi.kyivunisport.standings;

/** Завершений матч із затвердженим рахунком: вхідні дані для перерахунку таблиці. */
public record FinishedMatch(Long homeTeamId, Long awayTeamId, MatchScore score) {}
