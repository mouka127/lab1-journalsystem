package se.kth.journal.message.web;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import se.kth.journal.message.dto.CreateMessageThreadDTO;
import se.kth.journal.message.dto.MessageDTO;
import se.kth.journal.message.dto.SendMessageDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MessageSwaggerScenarioTest {

    @Autowired
    private MockMvc api;

    @Autowired
    private ObjectMapper json;

    @Test
    void patientWritesAndStaffReplies() throws Exception {
        CreateMessageThreadDTO thread = new CreateMessageThreadDTO();
        thread.setPatientId(5);
        thread.setPractitionerId(2);
        thread.setSubject("Fråga om provsvar");
        int threadId = created("/api/messages/threads/new", thread);

        send(10, threadId, "När kommer svaret?");
        send(3, threadId, "Provsvaren är klara.");

        List<MessageDTO> messages = json.readValue(
                ok("/api/messages/thread/" + threadId),
                new TypeReference<>() {});

        assertEquals("När kommer svaret?", messages.get(0).getContent());
        assertEquals(10, messages.get(0).getSenderId());
        assertEquals("Provsvaren är klara.", messages.get(1).getContent());
        assertEquals(3, messages.get(1).getSenderId());
    }

    private void send(int senderId, int threadId, String content) throws Exception {
        SendMessageDTO message = new SendMessageDTO();
        message.setSenderId(senderId);
        message.setThreadId(threadId);
        message.setContent(content);
        created("/api/messages/send", message);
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
