package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class CreateEncounterDTO {
    private int patientId;
    private int practitionerId;
    private String location;
    private String organization;
}
