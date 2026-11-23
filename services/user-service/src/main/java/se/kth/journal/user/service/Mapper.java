package se.kth.journal.user.service;

import se.kth.journal.user.dto.PatientDTO;
import se.kth.journal.user.dto.PractitionerDTO;
import se.kth.journal.user.dto.UserDTO;
import se.kth.journal.user.entity.Patient;
import se.kth.journal.user.entity.Practitioner;
import se.kth.journal.user.entity.User;

public class Mapper {

    public static String userName(User user) {
        if (user == null) {
            return null;
        }
        return user.getFirstName() + " " + user.getLastName();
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

    public static PatientDTO fromPatientToDTO(Patient patient) {
        User user = patient.getUser();
        PatientDTO dto = new PatientDTO();
        dto.setPatientId(patient.getId());
        dto.setUserId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPersonalNumber(patient.getPersonalNumber());
        return dto;
    }
}
