package se.kth.journal.entity;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name ="patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String personalNumber;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "patient")
    private List<Condition> conditions;

    @OneToMany(mappedBy = "patient")
    private List<Encounter> encounters;

    public Long getId() {
        return id;
    }

    public String getPersonalNumber() {
        return personalNumber;
    }

    public User getUser() {
        return user;
    }

    public List<Condition> getConditions() {
        return conditions;
    }

    public List<Encounter> getEncounters() {
        return encounters;
    }
}
