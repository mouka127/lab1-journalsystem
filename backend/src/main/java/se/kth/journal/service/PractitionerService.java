package se.kth.journal.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.CreateConditionDTO;
import se.kth.journal.dto.CreateEncounterDTO;
import se.kth.journal.dto.CreateObservationDTO;
import se.kth.journal.entity.Condition;
import se.kth.journal.entity.Encounter;
import se.kth.journal.entity.Observation;
import se.kth.journal.repository.*;

import java.time.LocalDateTime;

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

    public int createObservation(CreateObservationDTO dto){
        Observation observation = new Observation();
        observation.setDescription(dto.getText());
        observation.setPractitioner(practitionerRepository.findById(dto.getPractitionerId()).orElseThrow());
        observation.setPatient(patientRepository.findById(dto.getPatientId()).orElseThrow());
        observation.setEncounter(encounterRepository.findById(dto.getEncounterId()).orElseThrow());
        observationRepository.save(observation);
        return observation.getId();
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
}
