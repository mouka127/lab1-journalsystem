package se.kth.journal.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.*;
import se.kth.journal.entity.*;
import se.kth.journal.repository.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class  UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;

    @Transactional
    public int createUser(CreateUserDTO dto){
        if (userRepository.findByUsername(dto.getUsername())!=null){
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setRole(dto.getRole());
        userRepository.save(user);

        switch (dto.getRole()){
            case PATIENT -> {
                Patient patient = new Patient();
                patient.setUser(user);
                patient.setPersonalNumber(dto.getPersonalNumber());
                patientRepository.save(patient);
            }
            case DOCTOR, STAFF ->{
                Practitioner practitioner = new Practitioner();
                practitioner.setUser(user);
                practitioner.setTitle(dto.getTitle());
                practitionerRepository.save(practitioner);
            }
        }
        return user.getId();
    }

    public LoginDTO login(LoginRequestDTO dto){
        User user = userRepository.findByUsername(dto.getUsername());
        if (user == null || !user.getPassword().equals(dto.getPassword())){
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
            case PATIENT -> patientRepository.findByUser(user).ifPresent(p->{
                login.setPatientId(p.getId());
                login.setPersonalNumber(p.getPersonalNumber());
            });
            case DOCTOR,STAFF -> practitionerRepository.findByUser(user).ifPresent(p->{
                login.setPractitionerId(p.getId());
                login.setTitle(p.getTitle());
            });
        }
        return login;
    }

    public UserDTO findUserById(int id){
        User user = userRepository.findById(id).orElseThrow();
        return Mapper.fromUserToDTO(user);
    }

    public List<UserDTO> findAllUsers(){
        List<User> users = userRepository.findAll();
        if (users.isEmpty()){
            return new ArrayList<>();
        }
        List<UserDTO> dtos = new ArrayList<>();
        for (User user:users){
            dtos.add(Mapper.fromUserToDTO(user));
        }
        return dtos;
    }
}
