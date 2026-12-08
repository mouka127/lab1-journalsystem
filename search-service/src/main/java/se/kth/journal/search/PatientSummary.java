package se.kth.journal.search;

public record PatientSummary(
        int patientId,
        int userId,
        String firstName,
        String lastName,
        String email,
        String personalNumber
) {
}
