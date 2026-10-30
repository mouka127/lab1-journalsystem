package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Observation {
    Long id;
    String description;
    LocalDateTime recordedAt;

    @ManyToOne
    Encounter encounter;
}
