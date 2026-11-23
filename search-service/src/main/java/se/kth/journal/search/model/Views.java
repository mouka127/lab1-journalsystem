package se.kth.journal.search.model;

import java.util.List;

public final class Views {
    private Views() {
    }

    public record PatientSummary(
            int patientId,
            int userId,
            String firstName,
            String lastName,
            String email,
            String personalNumber
    ) {
    }

    public record PractitionerSummary(
            int practitionerId,
            int userId,
            String firstName,
            String lastName,
            String title,
            String role
    ) {
    }

    public record ConditionView(
            int id,
            String name,
            String text,
            int patientId,
            int practitionerId,
            String practitionerName
    ) {
    }

    public record ObservationView(
            int id,
            String description,
            String practitionerName,
            String patientName
    ) {
    }

    public record EncounterView(
            int id,
            String dateTime,
            String location,
            String organization,
            String practitionerName,
            String patientName,
            int patientId,
            int practitionerId,
            List<ObservationView> observations
    ) {
    }

    public record PatientHit(
            int patientId,
            String firstName,
            String lastName,
            String email,
            String personalNumber,
            List<String> conditions
    ) {
    }

    public record EncounterHit(
            int id,
            String dateTime,
            int patientId,
            String patientName,
            String location,
            String organization,
            String practitionerName,
            List<String> observations
    ) {
    }
}
