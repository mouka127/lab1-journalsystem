package se.kth.journal.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.CreateUserDTO;
import se.kth.journal.dto.LoginDTO;
import se.kth.journal.dto.LoginRequestDTO;
import se.kth.journal.entity.Patient;
import se.kth.journal.entity.Practitioner;
import se.kth.journal.entity.User;
import se.kth.journal.repository.PatientRepository;
import se.kth.journal.repository.PractitionerRepository;
import se.kth.journal.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;

    @Transactional
    public int createUser(CreateUserDTO dto){
        if (userRepository.findByUsername(dto.getUsername())!=null){
            throw new RuntimeException("Username already exists");
        }

        User user = new User();
        user.setUserName(dto.getUsername());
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
        login.setUsername(user.getUserName());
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
}
