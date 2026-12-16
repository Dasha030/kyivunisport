package ua.kpi.kyivunisport.tournament;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "tournament")
public class Tournament {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String sport;
    private LocalDate startDate;
    private LocalDate endDate;
    /** Код регламенту нарахування очок (див. ScoringPolicy.code()). */
    @Column(nullable = false)
    private String scoringPolicy;

    protected Tournament() {}

    public Tournament(String name, String sport, LocalDate startDate, LocalDate endDate, String scoringPolicy) {
        this.name = name;
        this.sport = sport;
        this.startDate = startDate;
        this.endDate = endDate;
        this.scoringPolicy = scoringPolicy;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getSport() { return sport; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getScoringPolicy() { return scoringPolicy; }
}
