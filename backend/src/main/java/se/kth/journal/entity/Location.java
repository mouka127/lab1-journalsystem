package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

@Entity
public class Location {
    Long id;
    String name;

    @ManyToOne
    Organization organization;
}
