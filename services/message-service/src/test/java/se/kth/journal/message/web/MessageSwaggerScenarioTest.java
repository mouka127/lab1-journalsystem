package se.kth.journal.message.web;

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
class MessageSwaggerScenarioTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void patientWritesAndStaffReplies() throws Exception {
        String threadBody = mockMvc.perform(post("/api/messages/threads/new")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "patientId": 5,
                                  "practitionerId": 2,
                                  "subject": "Fråga om provsvar"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").value(greaterThan(0)))
                .andReturn().getResponse().getContentAsString();
        int threadId = Integer.parseInt(threadBody);

        mockMvc.perform(post("/api/messages/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senderId": 10,
                                  "threadId": %d,
                                  "content": "När kommer svaret?"
                                }
                                """.formatted(threadId)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/messages/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senderId": 3,
                                  "threadId": %d,
                                  "content": "Provsvaren är klara."
                                }
                                """.formatted(threadId)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/messages/threads/patient/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subject").value("Fråga om provsvar"))
                .andExpect(jsonPath("$[0].practitionerId").value(2));

        mockMvc.perform(get("/api/messages/threads/practitioner/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientId").value(5));

        mockMvc.perform(get("/api/messages/thread/" + threadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").value("När kommer svaret?"))
                .andExpect(jsonPath("$[0].senderId").value(10))
                .andExpect(jsonPath("$[1].content").value("Provsvaren är klara."))
                .andExpect(jsonPath("$[1].senderId").value(3));

        mockMvc.perform(post("/api/messages/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"senderId": 10, "threadId": %d, "content": "   "}
                                """.formatted(threadId)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void swaggerDocumentListsTheMessageApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Message service"))
                .andExpect(jsonPath("$.paths['/api/messages/threads/new']").exists())
                .andExpect(jsonPath("$.paths['/api/messages/send']").exists())
                .andExpect(jsonPath("$.paths['/api/messages/thread/{threadId}']").exists());
    }
}
