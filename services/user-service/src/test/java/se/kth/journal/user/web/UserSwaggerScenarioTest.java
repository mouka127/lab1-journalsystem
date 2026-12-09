package se.kth.journal.user.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import se.kth.journal.user.dto.CreateUserDTO;
import se.kth.journal.user.dto.LoginDTO;
import se.kth.journal.user.dto.LoginRequestDTO;
import se.kth.journal.user.dto.PatientDTO;
import se.kth.journal.user.entity.Role;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserSwaggerScenarioTest {

    @Autowired
    private MockMvc api;

    @Autowired
    private ObjectMapper json;

    @Test
    void doctorStaffAndPatientCanRegisterAndSignIn() throws Exception {
        register("grace", "Grace", "Hopper", Role.DOCTOR, "Läkare", null);
        register("kurt", "Kurt", "Godel", Role.STAFF, "Sjuksköterska", null);
        register("ada", "Ada", "Lovelace", Role.PATIENT, null, "18151210-1234");

        LoginDTO ada = login("ada", "hemligt");
        assertEquals(Role.PATIENT, ada.getRole());
        assertEquals("Ada", ada.getFirstName());
        assertTrue(ada.getPatientId() > 0);

        PatientDTO patient = json.readValue(ok("/api/patients/" + ada.getPatientId()), PatientDTO.class);
        assertEquals("18151210-1234", patient.getPersonalNumber());
        assertEquals((int) ada.getUserId(), patient.getUserId());

        LoginDTO grace = login("grace", "hemligt");
        assertEquals(Role.DOCTOR, grace.getRole());
        assertEquals("Läkare", grace.getTitle());
        assertTrue(grace.getPractitionerId() > 0);
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("ada2", "Ada", "Lovelace", Role.PATIENT, null, "18151210-9999");

        LoginRequestDTO login = new LoginRequestDTO();
        login.setUsername("ada2");
        login.setPassword("fel");

        api.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(login)))
                .andExpect(status().isBadRequest());
    }

    private void register(String username, String firstName, String lastName, Role role, String title, String personalNumber) throws Exception {
        CreateUserDTO user = new CreateUserDTO();
        user.setUsername(username);
        user.setPassword("hemligt");
        user.setEmail(username + "@lab.se");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(role);
        user.setTitle(title);
        user.setPersonalNumber(personalNumber);

        api.perform(post("/api/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(user)))
                .andExpect(status().isCreated());
    }

    private LoginDTO login(String username, String password) throws Exception {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername(username);
        request.setPassword(password);

        String body = api.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readValue(body, LoginDTO.class);
    }

    private String ok(String path) throws Exception {
        return api.perform(get(path))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }
}
