package se.kth.journal.search;

import java.util.List;

public record EncounterHit(
        int id,
        String dateTime,
        String location,
        String organization,
        int patientId,
        String patientName,
        List<String> observations
) {
}
