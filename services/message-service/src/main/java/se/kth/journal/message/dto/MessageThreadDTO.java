package se.kth.journal.message.dto;

import lombok.Data;

@Data
public class MessageThreadDTO {
    private int id;
    private String subject;
    private int patientId;
    private int practitionerId;
}