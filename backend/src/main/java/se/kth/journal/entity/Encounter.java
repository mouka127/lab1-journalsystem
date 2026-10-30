package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Encounter {
    Long id;
    LocalDateTime dateTime;
    String notes;

    @ManyToOne
    Patient patient;

    @ManyToOne
    Practitioner practitioner;

    @ManyToOne
    Location location;
}
