package ua.kpi.kyivunisport.standings;

public record StandingRowDto(Long teamId, int played, int wins, int losses,
                             int setsWon, int setsLost, int points) {
    public static StandingRowDto from(StandingRow r) {
        return new StandingRowDto(r.getTeamId(), r.getPlayed(), r.getWins(), r.getLosses(),
                r.getSetsWon(), r.getSetsLost(), r.getPoints());
    }
}
