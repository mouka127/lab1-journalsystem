package se.kth.journal.message.dto;

import lombok.Data;

@Data
public class MessageThreadDTO {
    private int id;
    private String subject;
    private String patientName;
    private int patientId;
    private String practitionerName;
    private int practitionerId;
}
