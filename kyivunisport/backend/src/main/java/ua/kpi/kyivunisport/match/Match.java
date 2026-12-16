package ua.kpi.kyivunisport.match;

import jakarta.persistence.*;
import ua.kpi.kyivunisport.registration.Team;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Матч з протоколом (FR-06, FR-07). Після затвердження протокол блокується (CON-03):
 * мутації рахунку з LOCKED-стану неможливі.
 */
@Entity
@Table(name = "matches")
public class Match {
    public static final int MAX_SETS = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long tournamentId;
    private String stage;
    @ManyToOne(optional = false)
    @JoinColumn(name = "home_team_id")
    private Team homeTeam;
    @ManyToOne(optional = false)
    @JoinColumn(name = "away_team_id")
    private Team awayTeam;
    @ManyToOne(optional = false)
    @JoinColumn(name = "venue_id")
    private Venue venue;
    @Column(nullable = false)
    private LocalDateTime startsAt;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MatchStatus status = MatchStatus.SCHEDULED;
    @OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("setNo ASC")
    private List<SetScore> sets = new ArrayList<>();

    protected Match() {}

    public Match(Long tournamentId, String stage, Team homeTeam, Team awayTeam, Venue venue, LocalDateTime startsAt) {
        this.tournamentId = tournamentId;
        this.stage = stage;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.venue = venue;
        this.startsAt = startsAt;
    }

    public void addSet(int homePoints, int awayPoints) {
        requireEditable();
        if (sets.size() >= MAX_SETS) {
            throw new IllegalStateException("У матчі не може бути більше " + MAX_SETS + " партій");
        }
        sets.add(new SetScore(this, sets.size() + 1, homePoints, awayPoints));
        status = MatchStatus.PROTOCOL_DRAFT;
    }

    public void lock() {
        requireEditable();
        status = MatchStatus.LOCKED;
    }

    /** CON-03: виправлення затвердженого протоколу (лише організатор, з записом в аудит у сервісі). */
    public void reopenForCorrection() {
        if (status != MatchStatus.LOCKED) {
            throw new IllegalStateException("Виправляти можна лише затверджений протокол");
        }
        status = MatchStatus.CORRECTED;
        sets.clear();
    }

    public boolean isLocked() { return status == MatchStatus.LOCKED; }

    private void requireEditable() {
        if (isLocked()) {
            throw new IllegalStateException("Протокол затверджено, редагування заблоковано");
        }
    }

    public Long getId() { return id; }
    public Long getTournamentId() { return tournamentId; }
    public String getStage() { return stage; }
    public Team getHomeTeam() { return homeTeam; }
    public Team getAwayTeam() { return awayTeam; }
    public Venue getVenue() { return venue; }
    public LocalDateTime getStartsAt() { return startsAt; }
    public MatchStatus getStatus() { return status; }
    public List<SetScore> getSets() { return sets; }
}
