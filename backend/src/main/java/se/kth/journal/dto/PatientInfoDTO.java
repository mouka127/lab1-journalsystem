package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * All information om en patient: personuppgifter, diagnoser och
 * vårdkontakter (encounters) med tillhörande observationer.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientInfoDTO {
    private int patientId;
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String personalNumber;
    private List<ConditionDTO> conditions;
    private List<EncounterDTO> encounters;
}
