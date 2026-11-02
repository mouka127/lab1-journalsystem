package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateObservationDTO {
    private String text;
    private int encounterId;
    private int patientId;
    private int practitionerId;
}
