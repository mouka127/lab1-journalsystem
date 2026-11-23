package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class CreateConditionDTO {
    private String name;
    private String text;
    private int patientId;
    private int practitionerId;
}
