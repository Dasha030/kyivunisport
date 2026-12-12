package ua.kpi.kyivunisport.registration;

import jakarta.persistence.*;

/** FR-04: картка спортсмена-студента. */
@Entity
@Table(name = "player")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "team_id")
    private Team team;
    @Column(nullable = false)
    private String fullName;
    private String faculty;
    @Column(nullable = false)
    private String studentCardNo;
    /** Ігровий номер 1–99. */
    private int shirtNumber;
    private String position;
    private boolean medicalCleared;

    protected Player() {}

    public Player(Team team, String fullName, String studentCardNo, int shirtNumber) {
        if (shirtNumber < 1 || shirtNumber > 99) {
            throw new IllegalArgumentException("Ігровий номер має бути від 1 до 99");
        }
        this.team = team;
        this.fullName = fullName;
        this.studentCardNo = studentCardNo;
        this.shirtNumber = shirtNumber;
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public String getFullName() { return fullName; }
    public int getShirtNumber() { return shirtNumber; }
    public boolean isMedicalCleared() { return medicalCleared; }
}
