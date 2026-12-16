package ua.kpi.kyivunisport.registration;

import jakarta.persistence.*;

@Entity
@Table(name = "team")
public class Team {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String university;
    private String coachName;

    protected Team() {}

    public Team(String name, String university, String coachName) {
        this.name = name;
        this.university = university;
        this.coachName = coachName;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getUniversity() { return university; }
    public String getCoachName() { return coachName; }
}
