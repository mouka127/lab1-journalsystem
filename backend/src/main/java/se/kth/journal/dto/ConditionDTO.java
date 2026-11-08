package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ConditionDTO {
    private int id;
    private String name;
    private String text;
    private String practitionerName;
}
