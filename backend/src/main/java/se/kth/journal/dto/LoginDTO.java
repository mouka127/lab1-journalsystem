package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import se.kth.journal.entity.Role;

@Data
@AllArgsConstructor
@NoArgsConstructor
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
