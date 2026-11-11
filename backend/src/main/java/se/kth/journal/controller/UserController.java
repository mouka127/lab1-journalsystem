package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.CreateUserDTO;
import se.kth.journal.dto.LoginDTO;
import se.kth.journal.dto.LoginRequestDTO;
import se.kth.journal.dto.UserDTO;
import se.kth.journal.service.UserService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/users")
public class UserController {
    private final UserService userService;

    @PostMapping("/create")
    public ResponseEntity<Integer> createUser(@RequestBody CreateUserDTO dto){
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
        } catch (RuntimeException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<LoginDTO> login(@RequestBody LoginRequestDTO dto){
        try {
            return ResponseEntity.ok(userService.login(dto));
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public UserDTO findUserById(@PathVariable int id){
        return userService.findUserById(id);
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserDTO>> findAllUsers(){
        return ResponseEntity.ok(userService.findAllUsers());
    }
}
