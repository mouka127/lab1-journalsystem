package se.kth.journal.message.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.message.dto.CreateMessageThreadDTO;
import se.kth.journal.message.dto.MessageDTO;
import se.kth.journal.message.dto.MessageThreadDTO;
import se.kth.journal.message.dto.SendMessageDTO;
import se.kth.journal.message.service.MessagingService;

import java.util.List;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/messages")
@Tag(name = "Meddelanden")
public class MessageController {
    private final MessagingService messagingService;

    @PostMapping("/threads/new")
    @Operation(summary = "Starta en konversation")
    public ResponseEntity<Integer> createThread(@RequestBody CreateMessageThreadDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messagingService.createThread(dto));
    }

    @PostMapping("/send")
    @Operation(summary = "Skicka ett meddelande")
    public ResponseEntity<Integer> send(@RequestBody SendMessageDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(messagingService.sendMessage(dto));
    }

    @GetMapping("/threads/patient/{patientId}")
    public List<MessageThreadDTO> threadsForPatient(@PathVariable int patientId) {
        return messagingService.getThreadsForPatient(patientId);
    }

    @GetMapping("/threads/practitioner/{practitionerId}")
    public List<MessageThreadDTO> threadsForPractitioner(@PathVariable int practitionerId) {
        return messagingService.getThreadsForPractitioner(practitionerId);
    }

    @GetMapping("/thread/{threadId}")
    public List<MessageDTO> messagesInThread(@PathVariable int threadId) {
        return messagingService.getMessagesInThread(threadId);
    }
}