package se.kth.journal.search;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class SearchLogic {

    private SearchLogic() {
    }

    public static List<PatientHit> filterPatients(List<PatientSummary> patients,
                                                  List<ConditionView> conditions,
                                                  List<EncounterView> encounters,
                                                  String name,
                                                  String condition,
                                                  String personalNumber,
                                                  String email,
                                                  String location,
                                                  String q) {
        List<PatientHit> result = new ArrayList<>();
        for (PatientSummary patient : patients) {
            List<ConditionView> ownConditions = conditionsFor(patient.patientId(), conditions);
            List<EncounterView> ownEncounters = encountersFor(patient.patientId(), encounters);

            if (!isBlank(name) && !contains(fullName(patient.firstName(), patient.lastName()), name)) {
                continue;
            }
            if (!isBlank(condition) && !anyConditionMatches(ownConditions, condition)) {
                continue;
            }
            if (!isBlank(personalNumber) && !contains(patient.personalNumber(), personalNumber)) {
                continue;
            }
            if (!isBlank(email) && !contains(patient.email(), email)) {
                continue;
            }
            if (!isBlank(location) && !anyLocationMatches(ownEncounters, location)) {
                continue;
            }
            if (!isBlank(q) && !matchesFreeText(patient, ownConditions, ownEncounters, q)) {
                continue;
            }
            result.add(toHit(patient, ownConditions));
        }
        return result;
    }

    public static List<PractitionerSummary> filterPractitioners(List<PractitionerSummary> practitioners, String name) {
        List<PractitionerSummary> result = new ArrayList<>();
        for (PractitionerSummary practitioner : practitioners) {
            if (isBlank(name) || contains(fullName(practitioner.firstName(), practitioner.lastName()), name)) {
                result.add(practitioner);
            }
        }
        return result;
    }

    public static List<PatientHit> patientsForPractitioner(int practitionerId,
                                                           List<PatientSummary> patients,
                                                           List<ConditionView> conditions,
                                                           List<EncounterView> encounters) {
        List<PatientHit> result = new ArrayList<>();
        for (PatientSummary patient : patients) {
            boolean treated = false;
            for (EncounterView encounter : encounters) {
                if (encounter.patientId() == patient.patientId() && encounter.practitionerId() == practitionerId) {
                    treated = true;
                    break;
                }
            }
            if (!treated) {
                for (ConditionView condition : conditions) {
                    if (condition.patientId() == patient.patientId() && condition.practitionerId() == practitionerId) {
                        treated = true;
                        break;
                    }
                }
            }
            if (treated) {
                result.add(toHit(patient, conditionsFor(patient.patientId(), conditions)));
            }
        }
        return result;
    }

    public static List<EncounterHit> encountersOnDay(int practitionerId, String date, List<EncounterView> encounters) {
        if (isBlank(date) || !date.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("Datum måste anges som åååå-mm-dd");
        }
        String day = date.trim();

        List<EncounterView> matching = new ArrayList<>();
        for (EncounterView encounter : encounters) {
            if (encounter.practitionerId() == practitionerId
                    && encounter.dateTime() != null
                    && encounter.dateTime().startsWith(day)) {
                matching.add(encounter);
            }
        }
        matching.sort(Comparator.comparing(EncounterView::dateTime));

        List<EncounterHit> result = new ArrayList<>();
        for (EncounterView encounter : matching) {
            List<String> observations = new ArrayList<>();
            for (ObservationView observation : encounter.observations()) {
                observations.add(observation.description());
            }
            result.add(new EncounterHit(
                    encounter.id(),
                    encounter.dateTime(),
                    encounter.location(),
                    encounter.organization(),
                    encounter.patientId(),
                    encounter.patientName(),
                    observations
            ));
        }
        return result;
    }

    public static String fullName(String firstName, String lastName) {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }

    private static PatientHit toHit(PatientSummary patient, List<ConditionView> conditions) {
        List<String> names = new ArrayList<>();
        for (ConditionView condition : conditions) {
            names.add(condition.name());
        }
        return new PatientHit(
                patient.patientId(),
                patient.firstName(),
                patient.lastName(),
                patient.email(),
                patient.personalNumber(),
                names
        );
    }

    private static List<ConditionView> conditionsFor(int patientId, List<ConditionView> conditions) {
        List<ConditionView> result = new ArrayList<>();
        for (ConditionView condition : conditions) {
            if (condition.patientId() == patientId) {
                result.add(condition);
            }
        }
        return result;
    }

    private static List<EncounterView> encountersFor(int patientId, List<EncounterView> encounters) {
        List<EncounterView> result = new ArrayList<>();
        for (EncounterView encounter : encounters) {
            if (encounter.patientId() == patientId) {
                result.add(encounter);
            }
        }
        return result;
    }

    private static boolean anyConditionMatches(List<ConditionView> conditions, String term) {
        for (ConditionView condition : conditions) {
            if (contains(condition.name(), term) || contains(condition.text(), term)) {
                return true;
            }
        }
        return false;
    }

    private static boolean anyLocationMatches(List<EncounterView> encounters, String term) {
        for (EncounterView encounter : encounters) {
            if (contains(encounter.location(), term) || contains(encounter.organization(), term)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesFreeText(PatientSummary patient,
                                           List<ConditionView> conditions,
                                           List<EncounterView> encounters,
                                           String term) {
        if (contains(fullName(patient.firstName(), patient.lastName()), term)
                || contains(patient.email(), term)
                || contains(patient.personalNumber(), term)) {
            return true;
        }
        if (anyConditionMatches(conditions, term) || anyLocationMatches(encounters, term)) {
            return true;
        }
        for (EncounterView encounter : encounters) {
            for (ObservationView observation : encounter.observations()) {
                if (contains(observation.description(), term)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean contains(String value, String term) {
        if (value == null) {
            return false;
        }
        return value.toLowerCase(Locale.ROOT).contains(term.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

