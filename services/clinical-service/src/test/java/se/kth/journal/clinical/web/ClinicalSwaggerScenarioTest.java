package se.kth.journal.clinical.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClinicalSwaggerScenarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void doctorRecordsEncounterObservationAndDiagnosis() throws Exception {
        String encounterBody = mockMvc.perform(post("/api/encounters/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": 5,
                                  "practitionerId": 2,
                                  "location": "Rum 2",
                                  "organization": "CBH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(greaterThan(0)))
                .andReturn().getResponse().getContentAsString();
        int encounterId = Integer.parseInt(encounterBody);

        mockMvc.perform(post("/api/observations/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": "Blodtryck 120/80",
                                  "encounterId": %d,
                                  "patientId": 5,
                                  "practitionerId": 2
                                }
                                """.formatted(encounterId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/conditions/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Hypertoni",
                                  "text": "Nydiagnostiserad",
                                  "patientId": 5,
                                  "practitionerId": 2
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/encounters/" + encounterId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Rum 2"))
                .andExpect(jsonPath("$.patientId").value(5))
                .andExpect(jsonPath("$.observations[0].description").value("Blodtryck 120/80"));

        mockMvc.perform(get("/api/patients/5/journal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conditions[0].name").value("Hypertoni"))
                .andExpect(jsonPath("$.encounters[0].organization").value("CBH"))
                .andExpect(jsonPath("$.encounters[0].observations[0].description").value("Blodtryck 120/80"));

        mockMvc.perform(get("/api/patients/5/conditions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].practitionerId").value(2));

        mockMvc.perform(post("/api/observations/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "text": "Saknad träff",
                                  "encounterId": 9999,
                                  "patientId": 5,
                                  "practitionerId": 2
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void swaggerDocumentListsTheClinicalApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Clinical service"))
                .andExpect(jsonPath("$.paths['/api/encounters/new']").exists())
                .andExpect(jsonPath("$.paths['/api/observations/new']").exists())
                .andExpect(jsonPath("$.paths['/api/conditions/new']").exists())
                .andExpect(jsonPath("$.paths['/api/patients/{id}/journal']").exists());
    }
}
