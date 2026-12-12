package ua.kpi.kyivunisport.standings;

import jakarta.persistence.*;

@Entity
@Table(name = "standing_row",
       uniqueConstraints = @UniqueConstraint(columnNames = {"tournamentId", "teamId"}))
public class StandingRow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long tournamentId;
    private Long teamId;
    private int played;
    private int wins;
    private int losses;
    private int setsWon;
    private int setsLost;
    private int points;

    protected StandingRow() {}

    public StandingRow(Long tournamentId, Long teamId) {
        this.tournamentId = tournamentId;
        this.teamId = teamId;
    }

    public void apply(int setsFor, int setsAgainst, int pointsEarned) {
        played++;
        if (setsFor > setsAgainst) wins++; else losses++;
        setsWon += setsFor;
        setsLost += setsAgainst;
        points += pointsEarned;
    }

    public int setDifference() { return setsWon - setsLost; }

    public Long getTeamId() { return teamId; }
    public int getPlayed() { return played; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getSetsWon() { return setsWon; }
    public int getSetsLost() { return setsLost; }
    public int getPoints() { return points; }
}
