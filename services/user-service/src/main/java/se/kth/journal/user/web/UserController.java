package se.kth.journal.user.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.user.dto.CreateUserDTO;
import se.kth.journal.user.dto.LoginDTO;
import se.kth.journal.user.dto.LoginRequestDTO;
import se.kth.journal.user.dto.UserDTO;
import se.kth.journal.user.service.UserService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/users")
@Tag(name = "Användare")
public class UserController {
    private final UserService userService;

    @PostMapping("/create")
    @Operation(summary = "Skapa patient, läkare eller övrig personal")
    public ResponseEntity<Integer> createUser(@RequestBody CreateUserDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @PostMapping("/login")
    @Operation(summary = "Logga in")
    public ResponseEntity<LoginDTO> login(@RequestBody LoginRequestDTO dto) {
        return ResponseEntity.ok(userService.login(dto));
    }

    @GetMapping("/{id}")
    public UserDTO findUserById(@PathVariable int id) {
        return userService.findUserById(id);
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> findAllUsers() {
        return ResponseEntity.ok(userService.findAllUsers());
    }
}