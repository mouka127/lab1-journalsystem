package se.kth.journal.clinical.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import se.kth.journal.clinical.dto.DirectoryPatient;
import se.kth.journal.clinical.dto.DirectoryPractitioner;

import java.util.NoSuchElementException;

@Component
public class DirectoryClient {
    private final RestClient users;

    public DirectoryClient(@Value("${user.service.url}") String baseUrl) {
        this.users = RestClient.builder().baseUrl(baseUrl).build();
    }

    public DirectoryPatient patient(int id) {
        try {
            DirectoryPatient body = users.get()
                    .uri("/api/directory/patients/{id}", id)
                    .retrieve()
                    .body(DirectoryPatient.class);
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

    public DirectoryPractitioner practitioner(int id) {
        try {
            DirectoryPractitioner body = users.get()
                    .uri("/api/directory/practitioners/{id}", id)
                    .retrieve()
                    .body(DirectoryPractitioner.class);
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

    public static String patientName(DirectoryPatient patient) {
        return patient.getFirstName() + " " + patient.getLastName();
    }

    public static String practitionerName(DirectoryPractitioner practitioner) {
        String name = practitioner.getFirstName() + " " + practitioner.getLastName();
        if (practitioner.getTitle() == null || practitioner.getTitle().isBlank()) {
            return name;
        }
        return name + " (" + practitioner.getTitle() + ")";
    }
}
