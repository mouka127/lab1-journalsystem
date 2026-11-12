package se.kth.journal.service;

import se.kth.journal.dto.*;
import se.kth.journal.entity.*;

import java.util.ArrayList;
import java.util.List;

public class Mapper {

    public static String userName(User user) {
        if (user == null) {
            return null;
        }
        return user.getFirstName() + " " + user.getLastName();
    }

    public static String practitionerName(Practitioner practitioner) {
        if (practitioner == null || practitioner.getUser() == null) {
            return null;
        }

        String name = userName(practitioner.getUser());
        if (practitioner.getTitle() == null || practitioner.getTitle().isBlank()) {
            return name;
        }
        return name + " (" + practitioner.getTitle() + ")";
    }

    public static UserDTO fromUserToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUserName(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        return dto;
    }

    public static PractitionerDTO fromPractitionerToDTO(Practitioner practitioner) {
        User user = practitioner.getUser();
        PractitionerDTO dto = new PractitionerDTO();
        dto.setPractitionerId(practitioner.getId());
        dto.setUserId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setTitle(practitioner.getTitle());
        dto.setRole(user.getRole());
        return dto;
    }

    public static ObservationDTO fromObservationToDTO(Observation observation) {
        ObservationDTO dto = new ObservationDTO();
        dto.setId(observation.getId());
        dto.setDescription(observation.getDescription());
        dto.setPractitionerName(practitionerName(observation.getPractitioner()));
        dto.setPatientName(userName(observation.getPatient().getUser()));
        return dto;
    }

    public static ConditionDTO fromConditionToDTO(Condition condition) {
        ConditionDTO dto = new ConditionDTO();
        dto.setId(condition.getId());
        dto.setName(condition.getName());
        dto.setText(condition.getText());
        dto.setPractitionerName(practitionerName(condition.getPractitioner()));
        return dto;
    }

    public static EncounterDTO fromEncounterToDTO(Encounter encounter) {
        EncounterDTO dto = new EncounterDTO();
        dto.setId(encounter.getId());
        dto.setDateTime(encounter.getDateTime());
        dto.setLocation(encounter.getLocation());
        dto.setOrganization(encounter.getOrganization());
        dto.setPractitionerName(practitionerName(encounter.getPractitioner()));
        dto.setPatientName(userName(encounter.getPatient().getUser()));

        List<ObservationDTO> observationDTOs = new ArrayList<>();
        if (encounter.getObservations() != null) {
            for (Observation observation : encounter.getObservations()) {
                observationDTOs.add(fromObservationToDTO(observation));
            }
        }
        dto.setObservations(observationDTOs);
        return dto;
    }

    public static PatientDTO fromPatientToDTO(Patient patient) {
        User user = patient.getUser();
        PatientDTO dto = new PatientDTO();
        dto.setPatientId(patient.getId());
        dto.setUserId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPersonalNumber(patient.getPersonalNumber());
        dto.setConditions(new ArrayList<>());
        dto.setEncounters(new ArrayList<>());
        return dto;
    }

    public static PatientDTO fromPatientToDTO(Patient patient, List<Condition> conditions, List<Encounter> encounters) {

        PatientDTO dto = fromPatientToDTO(patient);

        List<ConditionDTO> conditionDTOs = new ArrayList<>();
        if (conditions != null) {
            for (Condition condition : conditions) {
                conditionDTOs.add(fromConditionToDTO(condition));
            }
        }
        dto.setConditions(conditionDTOs);

        List<EncounterDTO> encounterDTOs = new ArrayList<>();
        if (encounters != null) {
            for (Encounter encounter : encounters) {
                encounterDTOs.add(fromEncounterToDTO(encounter));
            }
        }
        dto.setEncounters(encounterDTOs);

        return dto;
    }

    public static MessageDTO fromMessageToDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSentAt(message.getSentAt());
        dto.setThreadId(message.getThread().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(userName(message.getSender()));
        return dto;
    }
    public static MessageThreadDTO fromMessageThreadToDTO(MessageThread thread) {
        MessageThreadDTO dto = new MessageThreadDTO();
        dto.setId(thread.getId());
        dto.setSubject(thread.getSubject());
        dto.setPatientId(thread.getPatient().getId());
        dto.setPatientName(userName(thread.getPatient().getUser()));
        dto.setPractitionerId(thread.getPractitioner().getId());
        dto.setPractitionerName(userName(thread.getPractitioner().getUser()));
        return dto;
    }
}