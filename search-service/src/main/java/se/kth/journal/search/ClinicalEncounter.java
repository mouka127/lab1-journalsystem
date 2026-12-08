package se.kth.journal.search;

import java.util.List;

public record ClinicalEncounter(
        int id,
        String dateTime,
        String location,
        String organization,
        int patientId,
        int practitionerId,
        List<ClinicalObservation> observations
) {
}
