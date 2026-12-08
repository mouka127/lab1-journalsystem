package se.kth.journal.search;

public record PractitionerSummary(
        int practitionerId,
        int userId,
        String firstName,
        String lastName,
        String title,
        String role
) {
}
