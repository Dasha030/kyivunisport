package ua.kpi.kyivunisport.registration;

import jakarta.persistence.*;

/**
 * Заявка команди на турнір (FR-03, FR-05). Правила життєвого циклу інкапсульовані тут
 * (діаграма станів з ЛР2): DRAFT → SUBMITTED → APPROVED | RETURNED → SUBMITTED.
 */
@Entity
@Table(name = "team_application")
public class TeamApplication {
    public static final int MIN_PLAYERS = 8;
    public static final int MAX_PLAYERS = 16;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id")
    private Team team;
    @Column(nullable = false)
    private Long tournamentId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;
    private String moderatorComment;

    protected TeamApplication() {}

    public TeamApplication(Team team, Long tournamentId) {
        this.team = team;
        this.tournamentId = tournamentId;
    }

    public void submit(long playersCount) {
        if (status != ApplicationStatus.DRAFT && status != ApplicationStatus.RETURNED) {
            throw new IllegalStateException("Подати можна лише чернетку або повернену заявку");
        }
        if (playersCount < MIN_PLAYERS || playersCount > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                    "У заявці має бути від " + MIN_PLAYERS + " до " + MAX_PLAYERS + " гравців");
        }
        status = ApplicationStatus.SUBMITTED;
        moderatorComment = null;
    }

    public void approve() {
        requireSubmitted();
        status = ApplicationStatus.APPROVED;
    }

    public void returnForRevision(String comment) {
        requireSubmitted();
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Потрібен коментар для доопрацювання");
        }
        status = ApplicationStatus.RETURNED;
        moderatorComment = comment;
    }

    private void requireSubmitted() {
        if (status != ApplicationStatus.SUBMITTED) {
            throw new IllegalStateException("Заявка не перебуває на розгляді");
        }
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public Long getTournamentId() { return tournamentId; }
    public ApplicationStatus getStatus() { return status; }
    public String getModeratorComment() { return moderatorComment; }
}
