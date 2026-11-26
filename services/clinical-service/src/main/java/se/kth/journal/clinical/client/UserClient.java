package se.kth.journal.clinical.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import se.kth.journal.clinical.dto.DirectoryPatientDTO;
import se.kth.journal.clinical.dto.DirectoryPractitionerDTO;

import java.util.NoSuchElementException;

@Component
public class UserClient {
    private final RestClient users;

    public UserClient(@Value("${user.service.url}") String baseUrl) {
        this.users = RestClient.builder().baseUrl(baseUrl).build();
    }

    public DirectoryPatientDTO patient(int id) {
        try {
            DirectoryPatientDTO body = users.get().uri("/api/directory/patients/{id}", id).retrieve().body(DirectoryPatientDTO.class);
            if (body == null) {
                throw new NoSuchElementException("Patient finns inte");
            }
            return body;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new NoSuchElementException("Patient finns inte");
            }
            throw new IllegalStateException("user-service svarade inte", e);
        }
    }

    public DirectoryPractitionerDTO practitioner(int id) {
        try {
            DirectoryPractitionerDTO body = users.get().uri("/api/directory/practitioners/{id}", id).retrieve().body(DirectoryPractitionerDTO.class);
            if (body == null) {
                throw new NoSuchElementException("Vårdpersonal finns inte");
            }
            return body;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new NoSuchElementException("Vårdpersonal finns inte");
            }
            throw new IllegalStateException("user-service svarade inte", e);
        }
    }

    public static String patientName(DirectoryPatientDTO patient) {
        return patient.getFirstName() + " " + patient.getLastName();
    }

    public static String practitionerName(DirectoryPractitionerDTO practitioner) {
        String name = practitioner.getFirstName() + " " + practitioner.getLastName();
        if (practitioner.getTitle() == null || practitioner.getTitle().isBlank()) {
            return name;
        }
        return name + " (" + practitioner.getTitle() + ")";
    }
}