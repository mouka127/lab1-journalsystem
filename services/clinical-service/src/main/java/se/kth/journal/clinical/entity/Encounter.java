package se.kth.journal.clinical.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "encounters")
public class Encounter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int practitionerId;
    private String practitionerName;
    private int patientId;
    private String patientName;
    private String organization;
    private String location;
    private LocalDateTime dateTime;
}
