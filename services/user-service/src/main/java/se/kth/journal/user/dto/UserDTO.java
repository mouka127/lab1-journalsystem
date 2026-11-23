package se.kth.journal.user.dto;

import lombok.Data;
import se.kth.journal.user.entity.Role;

@Data
public class UserDTO {
    private int id;
    private String userName;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
}
