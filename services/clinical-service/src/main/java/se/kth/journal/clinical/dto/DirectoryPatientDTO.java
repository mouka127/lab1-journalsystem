package se.kth.journal.clinical.dto;

import lombok.Data;

@Data
public class DirectoryPatientDTO {
    private int patientId;
    private int userId;
    private String firstName;
    private String lastName;
    private String email;
    private String personalNumber;
}