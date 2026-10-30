package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Practitioner {
    Long id;
    String firstName;
    String lastName;

    @OneToOne
    User user;

    @ManyToOne
    Organization organization;
}
