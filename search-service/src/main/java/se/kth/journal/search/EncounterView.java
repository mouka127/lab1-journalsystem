package se.kth.journal.search;

import java.util.List;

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
