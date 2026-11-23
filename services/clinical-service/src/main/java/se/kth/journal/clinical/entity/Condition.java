package se.kth.journal.clinical.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "conditions")
public class Condition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String text;
    private int patientId;
    private int practitionerId;
    private String practitionerName;
}
