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
    private final ConditionRepository conditionRepository;
    private final EncounterRepository encounterRepository;
    private final ObservationRepository observationRepository;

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

    /**
     * En patient ska kunna se all information om sig själv:
     * personuppgifter, diagnoser och vårdkontakter med observationer.
     */
    @Transactional
    public PatientInfoDTO getPatientInfo(int patientId){
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NoSuchElementException("Patient finns inte"));
        User user = patient.getUser();

        List<ConditionDTO> conditions = conditionRepository.findByPatient_Id(patientId).stream()
                .map(c -> new ConditionDTO(c.getId(), c.getName(), c.getText(), nameOf(c.getPractitioner())))
                .toList();

        // Gruppera observationerna per encounter så de kan visas under rätt vårdkontakt
        Map<Integer, List<ObservationDTO>> observationsByEncounter = observationRepository.findByPatient_Id(patientId).stream()
                .filter(o -> o.getEncounter() != null)
                .collect(Collectors.groupingBy(
                        o -> o.getEncounter().getId(),
                        Collectors.mapping(
                                o -> new ObservationDTO(o.getId(), o.getDescription(), nameOf(o.getPractitioner())),
                                Collectors.toList())));

        List<EncounterDTO> encounters = encounterRepository.findByPatient_IdOrderByDateTimeDesc(patientId).stream()
                .map(e -> new EncounterDTO(
                        e.getId(),
                        e.getDateTime(),
                        e.getLocation(),
                        e.getOrganization(),
                        nameOf(e.getPractitioner()),
                        observationsByEncounter.getOrDefault(e.getId(), new ArrayList<>())))
                .toList();

        return new PatientInfoDTO(
                patient.getId(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                patient.getPersonalNumber(),
                conditions,
                encounters);
    }

    private String nameOf(Practitioner practitioner){
        if (practitioner == null || practitioner.getUser() == null) return null;
        User u = practitioner.getUser();
        String name = u.getFirstName() + " " + u.getLastName();
        return practitioner.getTitle() == null || practitioner.getTitle().isBlank()
                ? name
                : name + " (" + practitioner.getTitle() + ")";
    }
}
