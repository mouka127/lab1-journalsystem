package se.kth.journal.message.dto;

import lombok.Data;

@Data
public class DirectoryPatient {
    private int patientId;
    private String firstName;
    private String lastName;
}
