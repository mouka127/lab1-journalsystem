package se.kth.journal.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import se.kth.journal.user.client.ClinicalClient;
import se.kth.journal.user.dto.JournalView;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserFlowTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ClinicalClient clinicalClient;

    @Test
    void registersPatientAndDoctorThenReturnsJournalShell() throws Exception {
        when(clinicalClient.journal(anyInt())).thenReturn(new JournalView());

        mvc.perform(post("/api/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ada","password":"secret","email":"ada@lab.se","firstName":"Ada","lastName":"Lovelace","role":"PATIENT","personalNumber":"181512101234"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/users/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"grace","password":"secret","email":"grace@lab.se","firstName":"Grace","lastName":"Hopper","role":"DOCTOR","title":"Läkare"}
                                """))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"grace","password":"secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DOCTOR"))
                .andExpect(jsonPath("$.practitionerId").value(1))
                .andExpect(jsonPath("$.title").value("Läkare"));

        mvc.perform(get("/api/patients/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.personalNumber").value("181512101234"))
                .andExpect(jsonPath("$.conditions").isArray());

        mvc.perform(get("/api/directory/practitioners/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("DOCTOR"));
    }
}
