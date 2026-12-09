package se.kth.journal.clinical.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import se.kth.journal.clinical.dto.CreateConditionDTO;
import se.kth.journal.clinical.dto.CreateEncounterDTO;
import se.kth.journal.clinical.dto.CreateObservationDTO;
import se.kth.journal.clinical.dto.JournalViewDTO;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClinicalSwaggerScenarioTest {

    @Autowired
    private MockMvc api;

    @Autowired
    private ObjectMapper json;

    @Test
    void doctorRecordsEncounterObservationAndDiagnosis() throws Exception {
        CreateEncounterDTO encounter = new CreateEncounterDTO();
        encounter.setPatientId(5);
        encounter.setPractitionerId(2);
        encounter.setLocation("Rum 2");
        encounter.setOrganization("CBH");
        int encounterId = created("/api/encounters/new", encounter);

        CreateObservationDTO observation = new CreateObservationDTO();
        observation.setText("Blodtryck 120/80");
        observation.setEncounterId(encounterId);
        observation.setPatientId(5);
        observation.setPractitionerId(2);
        created("/api/observations/new", observation);

        CreateConditionDTO condition = new CreateConditionDTO();
        condition.setName("Hypertoni");
        condition.setText("Nydiagnostiserad");
        condition.setPatientId(5);
        condition.setPractitionerId(2);
        created("/api/conditions/new", condition);

        JournalViewDTO journal = json.readValue(ok("/api/patients/5/journal"), JournalViewDTO.class);

        assertEquals("Hypertoni", journal.getConditions().get(0).getName());
        assertEquals("CBH", journal.getEncounters().get(0).getOrganization());
        assertEquals("Blodtryck 120/80", journal.getEncounters().get(0).getObservations().get(0).getDescription());
    }

    private int created(String path, Object body) throws Exception {
        String response = api.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Integer.parseInt(response);
    }

    private String ok(String path) throws Exception {
        return api.perform(get(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }
}
