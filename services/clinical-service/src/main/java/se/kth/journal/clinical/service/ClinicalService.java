package se.kth.journal.clinical.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.kth.journal.clinical.client.DirectoryClient;
import se.kth.journal.clinical.dto.*;
import se.kth.journal.clinical.entity.Condition;
import se.kth.journal.clinical.entity.Encounter;
import se.kth.journal.clinical.entity.Observation;
import se.kth.journal.clinical.repository.ConditionRepository;
import se.kth.journal.clinical.repository.EncounterRepository;
import se.kth.journal.clinical.repository.ObservationRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClinicalService {
    private final EncounterRepository encounterRepository;
    private final ObservationRepository observationRepository;
    private final ConditionRepository conditionRepository;
    private final DirectoryClient directoryClient;

    @Transactional
    public int createEncounter(CreateEncounterDTO dto) {
        DirectoryPatient patient = directoryClient.patient(dto.getPatientId());
        DirectoryPractitioner practitioner = directoryClient.practitioner(dto.getPractitionerId());

        Encounter encounter = new Encounter();
        encounter.setDateTime(LocalDateTime.now());
        encounter.setLocation(dto.getLocation());
        encounter.setOrganization(dto.getOrganization());
        encounter.setPatientId(patient.getPatientId());
        encounter.setPatientName(DirectoryClient.patientName(patient));
        encounter.setPractitionerId(practitioner.getPractitionerId());
        encounter.setPractitionerName(DirectoryClient.practitionerName(practitioner));
        encounterRepository.save(encounter);
        return encounter.getId();
    }

    public EncounterDTO getEncounterById(int id) {
        Encounter encounter = encounterRepository.findById(id).orElseThrow();
        return toEncounterDto(encounter);
    }

    public List<EncounterDTO> getAllEncounters() {
        List<EncounterDTO> dtos = new ArrayList<>();
        for (Encounter encounter : encounterRepository.findAll()) {
            dtos.add(toEncounterDto(encounter));
        }
        return dtos;
    }

    public List<EncounterDTO> getEncountersByPatient(int patientId) {
        List<EncounterDTO> dtos = new ArrayList<>();
        for (Encounter encounter : encounterRepository.findByPatientIdOrderByDateTimeDesc(patientId)) {
            dtos.add(toEncounterDto(encounter));
        }
        return dtos;
    }

    @Transactional
    public int createObservation(CreateObservationDTO dto) {
        Encounter encounter = encounterRepository.findById(dto.getEncounterId()).orElseThrow();
        DirectoryPatient patient = directoryClient.patient(dto.getPatientId());
        DirectoryPractitioner practitioner = directoryClient.practitioner(dto.getPractitionerId());

        Observation observation = new Observation();
        observation.setDescription(dto.getText());
        observation.setEncounter(encounter);
        observation.setPatientId(patient.getPatientId());
        observation.setPatientName(DirectoryClient.patientName(patient));
        observation.setPractitionerId(practitioner.getPractitionerId());
        observation.setPractitionerName(DirectoryClient.practitionerName(practitioner));
        observationRepository.save(observation);
        return observation.getId();
    }

    public ObservationDTO getObservationById(int id) {
        Observation observation = observationRepository.findById(id).orElseThrow();
        return toObservationDto(observation);
    }

    @Transactional
    public int createCondition(CreateConditionDTO dto) {
        DirectoryPatient patient = directoryClient.patient(dto.getPatientId());
        DirectoryPractitioner practitioner = directoryClient.practitioner(dto.getPractitionerId());

        Condition condition = new Condition();
        condition.setName(dto.getName());
        condition.setText(dto.getText());
        condition.setPatientId(patient.getPatientId());
        condition.setPractitionerId(practitioner.getPractitionerId());
        condition.setPractitionerName(DirectoryClient.practitionerName(practitioner));
        conditionRepository.save(condition);
        return condition.getId();
    }

    public ConditionDTO getConditionById(int id) {
        Condition condition = conditionRepository.findById(id).orElseThrow();
        return toConditionDto(condition);
    }

    public List<ConditionDTO> getAllConditions() {
        List<ConditionDTO> dtos = new ArrayList<>();
        for (Condition condition : conditionRepository.findAll()) {
            dtos.add(toConditionDto(condition));
        }
        return dtos;
    }

    public List<ConditionDTO> getConditionsByPatient(int patientId) {
        List<ConditionDTO> dtos = new ArrayList<>();
        for (Condition condition : conditionRepository.findByPatientId(patientId)) {
            dtos.add(toConditionDto(condition));
        }
        return dtos;
    }

    public JournalView journal(int patientId) {
        JournalView view = new JournalView();
        view.setConditions(getConditionsByPatient(patientId));
        view.setEncounters(getEncountersByPatient(patientId));
        return view;
    }

    private EncounterDTO toEncounterDto(Encounter encounter) {
        EncounterDTO dto = new EncounterDTO();
        dto.setId(encounter.getId());
        dto.setDateTime(encounter.getDateTime());
        dto.setLocation(encounter.getLocation());
        dto.setOrganization(encounter.getOrganization());
        dto.setPractitionerName(encounter.getPractitionerName());
        dto.setPatientName(encounter.getPatientName());
        dto.setPatientId(encounter.getPatientId());
        dto.setPractitionerId(encounter.getPractitionerId());

        List<ObservationDTO> observations = new ArrayList<>();
        for (Observation observation : observationRepository.findByEncounter_Id(encounter.getId())) {
            observations.add(toObservationDto(observation));
        }
        dto.setObservations(observations);
        return dto;
    }

    private ObservationDTO toObservationDto(Observation observation) {
        ObservationDTO dto = new ObservationDTO();
        dto.setId(observation.getId());
        dto.setDescription(observation.getDescription());
        dto.setPractitionerName(observation.getPractitionerName());
        dto.setPatientName(observation.getPatientName());
        return dto;
    }

    private ConditionDTO toConditionDto(Condition condition) {
        ConditionDTO dto = new ConditionDTO();
        dto.setId(condition.getId());
        dto.setName(condition.getName());
        dto.setText(condition.getText());
        dto.setPatientId(condition.getPatientId());
        dto.setPractitionerId(condition.getPractitionerId());
        dto.setPractitionerName(condition.getPractitionerName());
        return dto;
    }
}
