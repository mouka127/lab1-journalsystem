package se.kth.journal.entity;

import jakarta.persistence.Entity;

@Entity
public class User {
    Long id;
    String email;
    String passwordHash;
    Role role;
}
