package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class DirectoryPractitionerDTO {
    private int practitionerId;
    private int userId;
    private String firstName;
    private String lastName;
    private String title;
    private String role;
}