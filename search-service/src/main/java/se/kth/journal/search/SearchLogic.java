package se.kth.journal.search;

import se.kth.journal.search.model.Views.ConditionView;
import se.kth.journal.search.model.Views.EncounterHit;
import se.kth.journal.search.model.Views.EncounterView;
import se.kth.journal.search.model.Views.ObservationView;
import se.kth.journal.search.model.Views.PatientHit;
import se.kth.journal.search.model.Views.PatientSummary;
import se.kth.journal.search.model.Views.PractitionerSummary;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SearchLogic {
    private static final ZoneId STOCKHOLM = ZoneId.of("Europe/Stockholm");

    private SearchLogic() {
    }

    public static List<PatientHit> filterPatients(
            List<PatientSummary> patients,
            List<ConditionView> conditions,
            List<EncounterView> encounters,
            String name,
            String condition,
            String personalNumber,
            String email,
            String location,
            String freeText
    ) {
        List<PatientHit> hits = new ArrayList<>();
        for (PatientSummary patient : patients) {
            List<String> names = conditionNames(conditions, patient.patientId());
            if (!contains(fullName(patient), name)) {
                continue;
            }
            if (!contains(patient.personalNumber(), personalNumber)) {
                continue;
            }
            if (!contains(patient.email(), email)) {
                continue;
            }
            if (!blank(condition) && !conditionMatches(conditions, patient.patientId(), condition)) {
                continue;
            }
            if (!blank(location) && !locationMatches(encounters, patient.patientId(), location)) {
                continue;
            }
            if (!blank(freeText) && !freeTextMatches(patient, names, conditions, freeText)) {
                continue;
            }
            hits.add(toHit(patient, names));
        }
        return hits;
    }

    public static List<PractitionerSummary> filterPractitioners(List<PractitionerSummary> practitioners, String name) {
        List<PractitionerSummary> hits = new ArrayList<>();
        for (PractitionerSummary practitioner : practitioners) {
            String label = practitioner.firstName() + " " + practitioner.lastName() + " " + safe(practitioner.title());
            if (contains(label, name)) {
                hits.add(practitioner);
            }
        }
        return hits;
    }

    public static List<PatientHit> patientsForPractitioner(
            int practitionerId,
            List<PatientSummary> patients,
            List<ConditionView> conditions,
            List<EncounterView> encounters
    ) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (EncounterView encounter : encounters) {
            if (encounter.practitionerId() == practitionerId) {
                ids.add(encounter.patientId());
            }
        }
        for (ConditionView condition : conditions) {
            if (condition.practitionerId() == practitionerId) {
                ids.add(condition.patientId());
            }
        }
        List<PatientHit> hits = new ArrayList<>();
        for (PatientSummary patient : patients) {
            if (ids.contains(patient.patientId())) {
                hits.add(toHit(patient, conditionNames(conditions, patient.patientId())));
            }
        }
        return hits;
    }

    public static List<EncounterHit> encountersOnDay(
            int practitionerId,
            String date,
            List<EncounterView> encounters
    ) {
        String day = date;
        if (blank(day)) {
            day = LocalDate.now(STOCKHOLM).toString();
        }
        List<EncounterHit> hits = new ArrayList<>();
        for (EncounterView encounter : encounters) {
            if (encounter.practitionerId() != practitionerId) {
                continue;
            }
            if (encounter.dateTime() == null || !encounter.dateTime().startsWith(day)) {
                continue;
            }
            List<String> notes = new ArrayList<>();
            if (encounter.observations() != null) {
                for (ObservationView observation : encounter.observations()) {
                    if (observation.description() != null) {
                        notes.add(observation.description());
                    }
                }
            }
            hits.add(new EncounterHit(
                    encounter.id(),
                    encounter.dateTime(),
                    encounter.patientId(),
                    encounter.patientName(),
                    encounter.location(),
                    encounter.organization(),
                    encounter.practitionerName(),
                    notes
            ));
        }
        return hits;
    }

    private static PatientHit toHit(PatientSummary patient, List<String> names) {
        return new PatientHit(
                patient.patientId(),
                patient.firstName(),
                patient.lastName(),
                patient.email(),
                patient.personalNumber(),
                names
        );
    }

    private static List<String> conditionNames(List<ConditionView> conditions, int patientId) {
        List<String> names = new ArrayList<>();
        for (ConditionView condition : conditions) {
            if (condition.patientId() == patientId && condition.name() != null && !names.contains(condition.name())) {
                names.add(condition.name());
            }
        }
        return names;
    }

    private static boolean conditionMatches(List<ConditionView> conditions, int patientId, String query) {
        for (ConditionView condition : conditions) {
            if (condition.patientId() != patientId) {
                continue;
            }
            if (contains(condition.name(), query) || contains(condition.text(), query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean locationMatches(List<EncounterView> encounters, int patientId, String query) {
        for (EncounterView encounter : encounters) {
            if (encounter.patientId() != patientId) {
                continue;
            }
            if (contains(encounter.location(), query) || contains(encounter.organization(), query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean freeTextMatches(
            PatientSummary patient,
            List<String> names,
            List<ConditionView> conditions,
            String query
    ) {
        if (contains(fullName(patient), query) || contains(patient.email(), query) || contains(patient.personalNumber(), query)) {
            return true;
        }
        for (String name : names) {
            if (contains(name, query)) {
                return true;
            }
        }
        return conditionMatches(conditions, patient.patientId(), query);
    }

    private static String fullName(PatientSummary patient) {
        return safe(patient.firstName()) + " " + safe(patient.lastName());
    }

    private static boolean contains(String value, String query) {
        if (blank(query)) {
            return true;
        }
        if (value == null) {
            return false;
        }
        return value.toLowerCase().contains(query.trim().toLowerCase());
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
