package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class ObservationDTO {
    private int id;
    private String description;
    private String practitionerName;
    private String patientName;
}
