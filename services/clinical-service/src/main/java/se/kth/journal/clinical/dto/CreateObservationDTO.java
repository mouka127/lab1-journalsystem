package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class CreateObservationDTO {
    private String text;
    private int encounterId;
    private int patientId;
    private int practitionerId;
}
