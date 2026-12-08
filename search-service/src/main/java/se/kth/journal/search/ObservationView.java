package se.kth.journal.search;

public record ObservationView(
        int id,
        String description,
        String practitionerName,
        String patientName
) {
}
