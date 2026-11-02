package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateConditionDTO {
    private String name;
    private String text;
    private int patientId;
    private int practitionerId;
}
