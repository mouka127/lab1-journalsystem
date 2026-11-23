package se.kth.journal.user.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import se.kth.journal.user.dto.JournalView;

@Component
public class ClinicalClient {

    private final RestClient clinical;

    public ClinicalClient(@Value("${clinical.service.url}") String baseUrl) {
        this.clinical = RestClient.builder().baseUrl(baseUrl).build();
    }

    public JournalView journal(int patientId) {
        try {
            JournalView view = clinical.get()
                    .uri("/api/patients/{id}/journal", patientId)
                    .retrieve()
                    .body(JournalView.class);
            if (view == null) {
                return new JournalView();
            }
            return view;
        } catch (RestClientException e) {
            throw new IllegalStateException("clinical-service svarade inte", e);
        }
    }
}
