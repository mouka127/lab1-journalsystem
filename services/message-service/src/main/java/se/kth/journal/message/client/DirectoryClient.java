package se.kth.journal.message.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import se.kth.journal.message.dto.DirectoryPatient;
import se.kth.journal.message.dto.DirectoryPractitioner;
import se.kth.journal.message.dto.DirectoryUser;

import java.util.NoSuchElementException;

@Component
public class DirectoryClient {
    private final RestClient users;

    public DirectoryClient(@Value("${user.service.url}") String baseUrl) {
        this.users = RestClient.builder().baseUrl(baseUrl).build();
    }

    public DirectoryPatient patient(int id) {
        return get("/api/directory/patients/{id}", id, DirectoryPatient.class, "Patient finns inte");
    }

    public DirectoryPractitioner practitioner(int id) {
        return get("/api/directory/practitioners/{id}", id, DirectoryPractitioner.class, "Vårdpersonal finns inte");
    }

    public DirectoryUser user(int id) {
        return get("/api/directory/users/{id}", id, DirectoryUser.class, "Användare finns inte");
    }

    private <T> T get(String path, int id, Class<T> type, String missing) {
        try {
            T body = users.get().uri(path, id).retrieve().body(type);
            if (body == null) {
                throw new NoSuchElementException(missing);
            }
            return body;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404) {
                throw new NoSuchElementException(missing);
            }
            throw new IllegalStateException("user-service svarade inte", e);
        }
    }

    public static String name(String firstName, String lastName) {
        return firstName + " " + lastName;
    }
}
