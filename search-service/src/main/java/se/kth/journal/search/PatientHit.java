package se.kth.journal.search;

import java.util.List;

public record PatientHit(
        int patientId,
        String firstName,
        String lastName,
        String email,
        String personalNumber,
        List<String> conditions
) {
}
