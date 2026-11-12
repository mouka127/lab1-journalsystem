package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageThreadDTO {
    private int id;
    private String subject;
    private String patientName;
    private int patientId;
    private String practitionerName;
    private int practitionerId;
}
