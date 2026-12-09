package se.kth.journal.user.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserSwaggerScenarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void doctorStaffAndPatientCanRegisterAndSignIn() throws Exception {
        createUser("""
                {
                  "username": "grace",
                  "password": "hemligt",
                  "email": "grace@lab.se",
                  "firstName": "Grace",
                  "lastName": "Hopper",
                  "role": "DOCTOR",
                  "title": "Läkare"
                }
                """);
        createUser("""
                {
                  "username": "kurt",
                  "password": "hemligt",
                  "email": "kurt@lab.se",
                  "firstName": "Kurt",
                  "lastName": "Godel",
                  "role": "STAFF",
                  "title": "Sjuksköterska"
                }
                """);
        createUser("""
                {
                  "username": "ada",
                  "password": "hemligt",
                  "email": "ada@lab.se",
                  "firstName": "Ada",
                  "lastName": "Lovelace",
                  "role": "PATIENT",
                  "personalNumber": "18151210-1234"
                }
                """);

        mockMvc.perform(post("/api/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ada",
                                  "password": "hemligt",
                                  "email": "ada2@lab.se",
                                  "firstName": "Ada",
                                  "lastName": "Lovelace",
                                  "role": "PATIENT",
                                  "personalNumber": "18151210-9999"
                                }
                                """))
                .andExpect(status().isBadRequest());

        MvcResult login = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "ada", "password": "hemligt"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("PATIENT"))
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.patientId").value(greaterThan(0)))
                .andReturn();

        int patientId = com.jayway.jsonpath.JsonPath.read(login.getResponse().getContentAsString(), "$.patientId");
        int userId = com.jayway.jsonpath.JsonPath.read(login.getResponse().getContentAsString(), "$.userId");

        mockMvc.perform(get("/api/patients/" + patientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personalNumber").value("18151210-1234"))
                .andExpect(jsonPath("$.userId").value(userId));

        mockMvc.perform(get("/api/patients/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.firstName == 'Ada')]", hasSize(1)));

        MvcResult doctor = mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "grace", "password": "hemligt"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.title").value("Läkare"))
                .andExpect(jsonPath("$.practitionerId").value(greaterThan(0)))
                .andReturn();

        int practitionerId = com.jayway.jsonpath.JsonPath.read(doctor.getResponse().getContentAsString(), "$.practitionerId");
        mockMvc.perform(get("/api/practitioners/" + practitionerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Hopper"))
                .andExpect(jsonPath("$.role").value("DOCTOR"));

        mockMvc.perform(get("/api/practitioners/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.role == 'DOCTOR' || @.role == 'STAFF')]", hasSize(2)));

        mockMvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "ada", "password": "fel"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void swaggerDocumentListsTheUserApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("User service"))
                .andExpect(jsonPath("$.paths['/api/users/create']").exists())
                .andExpect(jsonPath("$.paths['/api/users/login']").exists())
                .andExpect(jsonPath("$.paths['/api/patients/{id}']").exists())
                .andExpect(jsonPath("$.paths['/api/practitioners/all']").exists());
    }

    private void createUser(String json) throws Exception {
        mockMvc.perform(post("/api/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(greaterThan(0)));
    }
}
