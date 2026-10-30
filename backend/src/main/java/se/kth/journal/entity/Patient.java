package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;

@Entity
public class Patient {
    Long id;
    String firstName;
    String lastName;
    String personalNumber;

    @OneToOne
    User user;
}
