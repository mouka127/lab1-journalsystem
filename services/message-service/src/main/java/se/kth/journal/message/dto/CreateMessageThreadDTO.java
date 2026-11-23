package se.kth.journal.message.dto;

import lombok.Data;

@Data
public class CreateMessageThreadDTO {
    private int patientId;
    private int practitionerId;
    private String subject;
}
