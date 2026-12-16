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
    private String playingPosition;
    private String studentCardScan;
    private String medicalCertificate;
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

    public void describe(String faculty, String playingPosition) {
        this.faculty = faculty;
        this.playingPosition = playingPosition;
    }

    public void attachStudentCardScan(String path) { this.studentCardScan = path; }

    public void attachMedicalCertificate(String path) { this.medicalCertificate = path; }

    /** Допуск організатора: можливий лише за наявності завантаженої довідки. */
    public void confirmMedicalClearance() {
        if (medicalCertificate == null) {
            throw new IllegalStateException("Медичну довідку не завантажено");
        }
        this.medicalCleared = true;
    }

    public Long getId() { return id; }
    public Team getTeam() { return team; }
    public String getFullName() { return fullName; }
    public String getFaculty() { return faculty; }
    public String getStudentCardNo() { return studentCardNo; }
    public int getShirtNumber() { return shirtNumber; }
    public String getPlayingPosition() { return playingPosition; }
    public String getStudentCardScan() { return studentCardScan; }
    public String getMedicalCertificate() { return medicalCertificate; }
    public boolean isMedicalCleared() { return medicalCleared; }
}
