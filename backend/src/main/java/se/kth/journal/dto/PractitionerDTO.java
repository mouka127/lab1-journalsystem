package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import se.kth.journal.entity.Role;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PractitionerDTO {
    private int practitionerId;
    private int userId;
    private String firstName;
    private String lastName;
    private String title;
    private Role role;
}
