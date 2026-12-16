package ua.kpi.kyivunisport.standings;

public record StandingRowDto(Long teamId, String teamName, int played, int wins, int losses,
                             int setsWon, int setsLost, int points) {
    public static StandingRowDto from(StandingRow r, String teamName) {
        return new StandingRowDto(r.getTeamId(), teamName, r.getPlayed(), r.getWins(), r.getLosses(),
                r.getSetsWon(), r.getSetsLost(), r.getPoints());
    }
}
