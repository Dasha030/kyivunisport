package ua.kpi.kyivunisport.tournament;

import java.time.LocalDate;

public record TournamentDto(Long id, String name, String sport, LocalDate startDate, LocalDate endDate) {
    public static TournamentDto from(Tournament t) {
        return new TournamentDto(t.getId(), t.getName(), t.getSport(), t.getStartDate(), t.getEndDate());
    }
}
