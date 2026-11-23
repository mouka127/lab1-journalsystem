package se.kth.journal.user.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.user.dto.CreateUserDTO;
import se.kth.journal.user.dto.LoginDTO;
import se.kth.journal.user.dto.LoginRequestDTO;
import se.kth.journal.user.dto.UserDTO;
import se.kth.journal.user.entity.Patient;
import se.kth.journal.user.entity.Practitioner;
import se.kth.journal.user.entity.User;
import se.kth.journal.user.repository.PatientRepository;
import se.kth.journal.user.repository.PractitionerRepository;
import se.kth.journal.user.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;

    @Transactional
    public int createUser(CreateUserDTO dto) {
        if (dto.getUsername() == null || dto.getUsername().isBlank()) {
            throw new IllegalArgumentException("Användarnamn saknas");
        }
        if (userRepository.findByUsername(dto.getUsername()) != null) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (dto.getRole() == null) {
            throw new IllegalArgumentException("Roll saknas");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setRole(dto.getRole());
        userRepository.save(user);

        switch (dto.getRole()) {
            case PATIENT -> {
                Patient patient = new Patient();
                patient.setUser(user);
                patient.setPersonalNumber(dto.getPersonalNumber());
                patientRepository.save(patient);
            }
            case DOCTOR, STAFF -> {
                Practitioner practitioner = new Practitioner();
                practitioner.setUser(user);
                practitioner.setTitle(dto.getTitle());
                practitionerRepository.save(practitioner);
            }
        }
        return user.getId();
    }

    public LoginDTO login(LoginRequestDTO dto) {
        User user = userRepository.findByUsername(dto.getUsername());
        if (user == null || !user.getPassword().equals(dto.getPassword())) {
            throw new IllegalArgumentException("Fel lösen");
        }

        LoginDTO login = new LoginDTO();
        login.setUserId(user.getId());
        login.setUsername(user.getUsername());
        login.setEmail(user.getEmail());
        login.setFirstName(user.getFirstName());
        login.setLastName(user.getLastName());
        login.setRole(user.getRole());

        switch (user.getRole()) {
            case PATIENT -> patientRepository.findByUser(user).ifPresent(p -> {
                login.setPatientId(p.getId());
                login.setPersonalNumber(p.getPersonalNumber());
            });
            case DOCTOR, STAFF -> practitionerRepository.findByUser(user).ifPresent(p -> {
                login.setPractitionerId(p.getId());
                login.setTitle(p.getTitle());
            });
        }
        return login;
    }

    public UserDTO findUserById(int id) {
        User user = userRepository.findById(id).orElseThrow();
        return Mapper.fromUserToDTO(user);
    }

    public List<UserDTO> findAllUsers() {
        List<UserDTO> dtos = new ArrayList<>();
        for (User user : userRepository.findAll()) {
            dtos.add(Mapper.fromUserToDTO(user));
        }
        return dtos;
    }
}
