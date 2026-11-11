package se.kth.journal.service;

import se.kth.journal.dto.*;
import se.kth.journal.entity.*;
import se.kth.journal.repository.PatientRepository;

import java.util.ArrayList;
import java.util.List;


public class Mapper {
    public static UserDTO fromUserToDTO(User user){
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUserName(user.getUsername());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        return dto;
    }

    public static PractitionerDTO fromPractitionerToDTO(Practitioner practitioner){
        PractitionerDTO dto = new PractitionerDTO();
        dto.setUserId(practitioner.getId());
        dto.setFirstName(practitioner.getUser().getFirstName());
        dto.setLastName(practitioner.getUser().getLastName());
        dto.setTitle(practitioner.getTitle());
        dto.setRole(practitioner.getUser().getRole());
        return dto;
    }

    public static EncounterDTO fromEncounterToDTO(Encounter encounter){
        EncounterDTO dto = new EncounterDTO();
        dto.setId(encounter.getId());
        dto.setPractitionerName(encounter.getPractitioner().getTitle() + " " +
                encounter.getPractitioner().getUser().getFirstName() + " " +
                encounter.getPractitioner().getUser().getLastName() + " ");
        dto.setPatientName(encounter.getPatient().getUser().getFirstName() + " " +
                encounter.getPatient().getUser().getLastName()+ " ");
        dto.setLocation(encounter.getLocation());
        dto.setOrganization(encounter.getOrganization());
        dto.setDateTime(encounter.getDateTime());
        List<Observation> observationList = encounter.getObservations();
        List<ObservationDTO> observationDTOList = new ArrayList<>();
        for (Observation observation:observationList){
            ObservationDTO observationDTO = Mapper.fromObservationToDTO(observation);
            observationDTOList.add(observationDTO);
        }
        dto.setObservations(observationDTOList);
        return dto;
    }

    public static ObservationDTO fromObservationToDTO(Observation observation){
        ObservationDTO dto = new ObservationDTO();
        dto.setId(observation.getEncounter().getId());
        dto.setDescription(observation.getDescription());
        dto.setPatientName(observation.getPatient().getUser().getFirstName() + " " +
                observation.getPatient().getUser().getLastName() +" ");
        dto.setPractitionerName(observation.getPractitioner().getTitle() + " " +
                observation.getPractitioner().getUser().getFirstName() + " " +
                observation.getPractitioner().getUser().getLastName() + " ");
        return dto;
    }

    public static PatientDTO fromPatientToDTO(Patient patient){
        PatientDTO dto = new PatientDTO();
        dto.setPatientId(patient.getId());
        dto.setFirstName(patient.getUser().getFirstName());
        dto.setLastName(patient.getUser().getLastName());
        dto.setPersonalNumber(patient.getPersonalNumber());
        return dto;
    }
}
