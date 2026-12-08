package se.kth.journal.search;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class SearchService {

    @Inject
    @RestClient
    UserApi userApi;

    @Inject
    @RestClient
    ClinicalApi clinicalApi;

    public List<PatientHit> searchPatients(String name, String condition, String personalNumber,
                                           String email, String location, String q) {
        List<PatientSummary> patients = userApi.allPatients();
        List<PractitionerSummary> practitioners = userApi.allPractitioners();
        return SearchLogic.filterPatients(
                patients,
                conditionViews(practitioners),
                encounterViews(patients, practitioners),
                name, condition, personalNumber, email, location, q
        );
    }

    public List<PractitionerSummary> searchPractitioners(String name) {
        return SearchLogic.filterPractitioners(userApi.allPractitioners(), name);
    }

    public List<PatientHit> patientsForPractitioner(int practitionerId) {
        List<PatientSummary> patients = userApi.allPatients();
        List<PractitionerSummary> practitioners = userApi.allPractitioners();
        return SearchLogic.patientsForPractitioner(
                practitionerId,
                patients,
                conditionViews(practitioners),
                encounterViews(patients, practitioners)
        );
    }

    public List<EncounterHit> encountersOnDay(int practitionerId, String date) {
        List<PatientSummary> patients = userApi.allPatients();
        List<PractitionerSummary> practitioners = userApi.allPractitioners();
        return SearchLogic.encountersOnDay(practitionerId, date, encounterViews(patients, practitioners));
    }

    private List<ConditionView> conditionViews(List<PractitionerSummary> practitioners) {
        Map<Integer, String> practitionerNames = practitionerNames(practitioners);
        List<ConditionView> result = new ArrayList<>();
        for (ClinicalCondition condition : clinicalApi.allConditions()) {
            result.add(new ConditionView(
                    condition.id(),
                    condition.name(),
                    condition.text(),
                    condition.patientId(),
                    condition.practitionerId(),
                    practitionerNames.getOrDefault(condition.practitionerId(), "")
            ));
        }
        return result;
    }

    private List<EncounterView> encounterViews(List<PatientSummary> patients, List<PractitionerSummary> practitioners) {
        Map<Integer, String> practitionerNames = practitionerNames(practitioners);
        Map<Integer, String> patientNames = new HashMap<>();
        for (PatientSummary patient : patients) {
            patientNames.put(patient.patientId(), SearchLogic.fullName(patient.firstName(), patient.lastName()));
        }

        List<EncounterView> result = new ArrayList<>();
        for (ClinicalEncounter encounter : clinicalApi.allEncounters()) {
            String practitionerName = practitionerNames.getOrDefault(encounter.practitionerId(), "");
            String patientName = patientNames.getOrDefault(encounter.patientId(), "");

            List<ObservationView> observations = new ArrayList<>();
            if (encounter.observations() != null) {
                for (ClinicalObservation observation : encounter.observations()) {
                    observations.add(new ObservationView(
                            observation.id(),
                            observation.description(),
                            practitionerName,
                            patientName
                    ));
                }
            }

            result.add(new EncounterView(
                    encounter.id(),
                    encounter.dateTime(),
                    encounter.location(),
                    encounter.organization(),
                    practitionerName,
                    patientName,
                    encounter.patientId(),
                    encounter.practitionerId(),
                    observations
            ));
        }
        return result;
    }

    private Map<Integer, String> practitionerNames(List<PractitionerSummary> practitioners) {
        Map<Integer, String> names = new HashMap<>();
        for (PractitionerSummary practitioner : practitioners) {
            names.put(practitioner.practitionerId(), SearchLogic.fullName(practitioner.firstName(), practitioner.lastName()));
        }
        return names;
    }
}
