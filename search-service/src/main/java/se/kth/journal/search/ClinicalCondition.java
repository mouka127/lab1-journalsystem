package se.kth.journal.search;

public record ClinicalCondition(
        int id,
        String name,
        String text,
        int patientId,
        int practitionerId
) {
}
