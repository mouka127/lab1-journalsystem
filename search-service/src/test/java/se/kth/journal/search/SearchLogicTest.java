package se.kth.journal.search;

import org.junit.jupiter.api.Test;
import se.kth.journal.search.model.Views.ConditionView;
import se.kth.journal.search.model.Views.EncounterHit;
import se.kth.journal.search.model.Views.EncounterView;
import se.kth.journal.search.model.Views.ObservationView;
import se.kth.journal.search.model.Views.PatientHit;
import se.kth.journal.search.model.Views.PatientSummary;
import se.kth.journal.search.model.Views.PractitionerSummary;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchLogicTest {

    private final List<PatientSummary> patients = List.of(
            new PatientSummary(1, 10, "Ada", "Lovelace", "ada@lab.se", "18151210-1234"),
            new PatientSummary(2, 11, "Alan", "Turing", "alan@lab.se", "19120623-9999")
    );

    private final List<ConditionView> conditions = List.of(
            new ConditionView(4, "Astma", "Ansträngningsutlöst", 1, 7, "Grace Hopper"),
            new ConditionView(5, "Diabetes", "Typ 2", 2, 8, "Kurt Gödel")
    );

    private final List<EncounterView> encounters = List.of(
            new EncounterView(
                    20,
                    "2026-11-23 09:15:00",
                    "Rum 2",
                    "CBH",
                    "Grace Hopper",
                    "Ada Lovelace",
                    1,
                    7,
                    List.of(new ObservationView(1, "Kontroll av andning", "Grace Hopper", "Ada Lovelace"))
            ),
            new EncounterView(
                    21,
                    "2026-11-22 14:00:00",
                    "Rum 4",
                    "CBH",
                    "Grace Hopper",
                    "Alan Turing",
                    2,
                    7,
                    List.of()
            )
    );

    @Test
    void filtersPatientsByNameAndCondition() {
        List<PatientHit> byName = SearchLogic.filterPatients(patients, conditions, encounters, "ada", null, null, null, null, null);
        assertEquals(1, byName.size());
        assertEquals("Astma", byName.get(0).conditions().get(0));

        List<PatientHit> byCondition = SearchLogic.filterPatients(patients, conditions, encounters, null, "diab", null, null, null, null);
        assertEquals(List.of(2), byCondition.stream().map(PatientHit::patientId).toList());

        List<PatientHit> byNumber = SearchLogic.filterPatients(patients, conditions, encounters, null, null, "19120623", null, null, null);
        assertEquals("Alan", byNumber.get(0).firstName());

        List<PatientHit> byPlace = SearchLogic.filterPatients(patients, conditions, encounters, null, null, null, null, "rum 2", null);
        assertEquals(1, byPlace.size());
    }

    @Test
    void findsPatientsAndDayEncountersForPractitioner() {
        List<PatientHit> ownPatients = SearchLogic.patientsForPractitioner(7, patients, conditions, encounters);
        assertEquals(2, ownPatients.size());
        assertTrue(SearchLogic.patientsForPractitioner(8, patients, conditions, encounters).stream()
                .anyMatch(hit -> hit.patientId() == 2));

        List<EncounterHit> day = SearchLogic.encountersOnDay(7, "2026-11-23", encounters);
        assertEquals(1, day.size());
        assertEquals("Kontroll av andning", day.get(0).observations().get(0));
        assertEquals("Ada Lovelace", day.get(0).patientName());
    }

    @Test
    void filtersPractitionersByName() {
        List<PractitionerSummary> practitioners = List.of(
                new PractitionerSummary(7, 3, "Grace", "Hopper", "Läkare", "DOCTOR"),
                new PractitionerSummary(8, 4, "Kurt", "Gödel", "Specialist", "DOCTOR")
        );
        assertEquals(7, SearchLogic.filterPractitioners(practitioners, "hop").get(0).practitionerId());
    }
}
