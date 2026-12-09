package se.kth.journal.search;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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
    void downstreamServices() {
        when(userApi.allPatients()).thenReturn(List.of(
                new PatientSummary(1, 10, "Ada", "Lovelace", "ada@lab.se", "18151210-1234"),
                new PatientSummary(2, 11, "Alan", "Turing", "alan@lab.se", "19120623-9999")
        ));
        when(userApi.allPractitioners()).thenReturn(List.of(
                new PractitionerSummary(7, 3, "Grace", "Hopper", "Läkare", "DOCTOR"),
                new PractitionerSummary(8, 4, "Kurt", "Godel", "Sjuksköterska", "STAFF")
        ));
        when(clinicalApi.allConditions()).thenReturn(List.of(
                new ClinicalCondition(4, "Astma", "Ansträngningsutlöst", 1, 7),
                new ClinicalCondition(5, "Diabetes", "Typ 2", 2, 8)
        ));
        when(clinicalApi.allEncounters()).thenReturn(List.of(
                new ClinicalEncounter(
                        20,
                        "2026-11-23 09:15:00",
                        "Rum 2",
                        "CBH",
                        1,
                        7,
                        List.of(new ClinicalObservation(1, "Kontroll av andning"))
                ),
                new ClinicalEncounter(
                        21,
                        "2026-11-22 14:00:00",
                        "Rum 4",
                        "CBH",
                        2,
                        7,
                        List.of()
                )
        ));
    }

    @Test
    void doctorSearchesPatientsAndTheDaysEncounters() {
        given()
                .when().get("/api/search/patients?name=ada")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].firstName", equalTo("Ada"))
                .body("[0].conditions", hasItem("Astma"));

        given()
                .when().get("/api/search/patients?condition=diab")
                .then().statusCode(200)
                .body("[0].patientId", equalTo(2));

        given()
                .when().get("/api/search/patients?personalNumber=19120623")
                .then().statusCode(200)
                .body("[0].lastName", equalTo("Turing"));

        given()
                .when().get("/api/search/patients?location=Rum 2")
                .then().statusCode(200)
                .body("[0].patientId", equalTo(1));

        given()
                .when().get("/api/search/practitioners?name=grace")
                .then().statusCode(200)
                .body("[0].practitionerId", equalTo(7))
                .body("[0].role", equalTo("DOCTOR"));

        given()
                .when().get("/api/search/practitioners/7/patients")
                .then().statusCode(200)
                .body("patientId", hasItem(1))
                .body("patientId", hasItem(2));

        given()
                .when().get("/api/search/practitioners/7/encounters?date=2026-11-23")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].patientName", equalTo("Ada Lovelace"))
                .body("[0].observations", hasItem("Kontroll av andning"));
    }

    @Test
    void swaggerDocumentListsTheSearchApi() {
        given()
                .accept("application/json")
                .when().get("/q/openapi")
                .then().statusCode(200)
                .body(containsString("/api/search/patients"))
                .body(containsString("/api/search/practitioners/{practitionerId}/encounters"));
    }
}
