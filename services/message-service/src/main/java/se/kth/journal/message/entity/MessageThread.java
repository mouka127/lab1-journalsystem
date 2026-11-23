package se.kth.journal.message.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(name = "message_threads")
public class MessageThread {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String subject;
    private int patientId;
    private String patientName;
    private int practitionerId;
    private String practitionerName;
}
