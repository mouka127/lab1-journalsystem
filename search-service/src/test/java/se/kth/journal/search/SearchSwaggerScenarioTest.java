package se.kth.journal.search;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.path.json.JsonPath;
import io.smallrye.mutiny.Uni;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@QuarkusTest
class SearchSwaggerScenarioTest {

    @InjectMock
    @RestClient
    UserApi userApi;

    @InjectMock
    @RestClient
    ClinicalApi clinicalApi;

    @BeforeEach
    void otherServices() {
        when(userApi.allPatients()).thenReturn(Uni.createFrom().item(List.of(
                new PatientSummary(1, 10, "Ada", "Lovelace", "ada@lab.se", "18151210-1234"),
                new PatientSummary(2, 11, "Alan", "Turing", "alan@lab.se", "19120623-9999")
        )));
        when(userApi.allPractitioners()).thenReturn(Uni.createFrom().item(List.of(
                new PractitionerSummary(7, 3, "Grace", "Hopper", "Läkare", "DOCTOR")
        )));
        when(clinicalApi.allConditions()).thenReturn(Uni.createFrom().item(List.of(
                new ClinicalCondition(4, "Astma", "Ansträngningsutlöst", 1, 7),
                new ClinicalCondition(5, "Diabetes", "Typ 2", 2, 7)
        )));
        when(clinicalApi.allEncounters()).thenReturn(Uni.createFrom().item(List.of(
                new ClinicalEncounter(20, "2026-11-23 09:15:00", "Rum 2", "CBH", 1, 7,
                        List.of(new ClinicalObservation(1, "Kontroll av andning"))),
                new ClinicalEncounter(21, "2026-11-22 14:00:00", "Rum 4", "CBH", 2, 7, List.of())
        )));
    }

    @Test
    void doctorSearchesPatientsAndTheDaysEncounters() {
        JsonPath byName = get("/api/search/patients?name=ada");
        assertEquals("Ada", byName.getString("[0].firstName"));
        assertEquals("Astma", byName.getString("[0].conditions[0]"));

        JsonPath byCondition = get("/api/search/patients?condition=diab");
        assertEquals(2, byCondition.getInt("[0].patientId"));

        JsonPath day = get("/api/search/practitioners/7/encounters?date=2026-11-23");
        assertEquals("Ada Lovelace", day.getString("[0].patientName"));
        assertEquals("Kontroll av andning", day.getString("[0].observations[0]"));
    }

    private JsonPath get(String path) {
        return given().when().get(path).then().statusCode(200).extract().jsonPath();
    }
}