package se.kth.journal.user.dto;

import lombok.Data;
import se.kth.journal.user.entity.Role;

@Data
public class CreateUserDTO {
    private String username;
    private String password;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private String title;
    private String personalNumber;
}
