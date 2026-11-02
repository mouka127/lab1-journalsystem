package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateEncounterDTO {
    private int patientId;
    private int practitionerId;
    private String location;
    private String organization;
}
