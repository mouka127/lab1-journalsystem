package se.kth.journal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.*;
import se.kth.journal.entity.*;
import se.kth.journal.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PractitionerService {
    private final PractitionerRepository practitionerRepository;
    private final PatientRepository patientRepository;
    private final EncounterRepository encounterRepository;
    private final ObservationRepository observationRepository;
    private final ConditionRepository conditionRepository;

    public int createEncounter(CreateEncounterDTO dto){
        Encounter encounter = new Encounter();
        encounter.setDateTime(LocalDateTime.now());
        encounter.setLocation(dto.getLocation());
        encounter.setOrganization(dto.getOrganization());
        encounter.setPractitioner(practitionerRepository.findById(dto.getPractitionerId()).orElseThrow());
        encounter.setPatient(patientRepository.findById(dto.getPatientId()).orElseThrow());
        encounterRepository.save(encounter);
        return encounter.getId();
    }

    public EncounterDTO getEncounterById(int id){
        Encounter encounter = encounterRepository.findById(id).orElseThrow();
        return Mapper.fromEncounterToDTO(encounter);
    }

    public int createObservation(CreateObservationDTO dto){
        Observation observation = new Observation();
        observation.setDescription(dto.getText());
        observation.setPractitioner(practitionerRepository.findById(dto.getPractitionerId()).orElseThrow());
        observation.setPatient(patientRepository.findById(dto.getPatientId()).orElseThrow());
        observation.setEncounter(encounterRepository.findById(dto.getEncounterId()).orElseThrow());
        observationRepository.save(observation);
        return observation.getId();
    }

    public ObservationDTO getObservationById(int id){
        Observation observation = observationRepository.findById(id).orElseThrow();
        return Mapper.fromObservationToDTO(observation);
    }

    public int createCondition(CreateConditionDTO dto){
        Condition condition = new Condition();
        condition.setName(dto.getName());
        condition.setText(dto.getText());
        condition.setPatient(patientRepository.findById(dto.getPatientId()).orElseThrow());
        condition.setPractitioner(practitionerRepository.findById(dto.getPractitionerId()).orElseThrow());
        conditionRepository.save(condition);
        return condition.getId();
    }

    public ConditionDTO getConditionById(int id){
        Condition condition = conditionRepository.findById(id).orElseThrow();
        return Mapper.fromConditionToDTO(condition);
    }

    public PractitionerDTO getPractitionerById(int id){
        Practitioner practitioner = practitionerRepository.findById(id).orElseThrow();
        return Mapper.fromPractitionerToDTO(practitioner);
    }

    public List<PractitionerDTO> getAllPractitioners(){
        List<Practitioner> practitioners = practitionerRepository.findAll();
        if (practitioners.isEmpty()){
            return new ArrayList<>();
        }
        List<PractitionerDTO> dtos = new ArrayList<>();
        for (Practitioner practitioner:practitioners){
            PractitionerDTO dto = Mapper.fromPractitionerToDTO(practitioner);
            dtos.add(dto);
        }
        return dtos;
    }
}
