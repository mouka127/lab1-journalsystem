package se.kth.journal.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Message {
    Long id;
    String content;
    LocalDateTime sentAt;

    @ManyToOne
    User sender;

    @ManyToOne
    User recipient;
}
