package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class ConditionDTO {
    private int id;
    private String name;
    private String text;
    private int patientId;
    private int practitionerId;
    private String practitionerName;
}
