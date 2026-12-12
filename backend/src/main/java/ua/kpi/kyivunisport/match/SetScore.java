package ua.kpi.kyivunisport.match;

import jakarta.persistence.*;

@Entity
@Table(name = "set_score")
public class SetScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "match_id")
    private Match match;
    private int setNo;
    private int homePoints;
    private int awayPoints;

    protected SetScore() {}

    SetScore(Match match, int setNo, int homePoints, int awayPoints) {
        this.match = match;
        this.setNo = setNo;
        this.homePoints = homePoints;
        this.awayPoints = awayPoints;
    }

    public int getSetNo() { return setNo; }
    public int getHomePoints() { return homePoints; }
    public int getAwayPoints() { return awayPoints; }
}
