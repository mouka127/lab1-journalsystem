package se.kth.journal.clinical.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "observations")
public class Observation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String description;

    @ManyToOne
    @JoinColumn(name = "encounter_id")
    private Encounter encounter;

    private int patientId;
    private String patientName;
    private int practitionerId;
    private String practitionerName;
}
