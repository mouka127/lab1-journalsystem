package se.kth.journal.user.dto;

import lombok.Data;
import se.kth.journal.user.entity.Role;

@Data
public class LoginDTO {
    private long userId;
    private String username;
    private String email;
    private Role role;
    private long patientId;
    private long practitionerId;
    private String firstName;
    private String lastName;
    private String title;
    private String personalNumber;
}
