package se.kth.journal.user.dto;

import lombok.Data;
import se.kth.journal.user.entity.Role;

@Data
public class PractitionerDTO {
    private int practitionerId;
    private int userId;
    private String firstName;
    private String lastName;
    private String title;
    private Role role;
}
