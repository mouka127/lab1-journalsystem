package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

@Entity
public class Condition {
    Long id;
    String name;
    String code;
    LocalDate diagnosedAt;

    @ManyToOne
    Patient patient;

    @ManyToOne
    Encounter encounter;

    @ManyToOne
    Practitioner practitioner;
}
