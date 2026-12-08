package se.kth.journal.search;

public record ConditionView(
        int id,
        String name,
        String text,
        int patientId,
        int practitionerId,
        String practitionerName
) {
}
