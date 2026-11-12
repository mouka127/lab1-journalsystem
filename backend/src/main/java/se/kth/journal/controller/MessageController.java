package se.kth.journal.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.*;
import se.kth.journal.service.MessagingService;

import java.util.List;
import java.util.NoSuchElementException;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/messages")
public class MessageController {

    private final MessagingService messagingService;

    @PostMapping("/threads/new")
    public ResponseEntity<Integer> createThread(@RequestBody CreateMessageThreadDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(messagingService.createThread(dto));
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/send")
    public ResponseEntity<Integer> send(@RequestBody SendMessageDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(messagingService.sendMessage(dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (NoSuchElementException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/threads/patient/{patientId}")
    public ResponseEntity<List<MessageThreadDTO>> threadsForPatient(@PathVariable int patientId) {
        return ResponseEntity.ok(messagingService.getThreadsForPatient(patientId));
    }

    @GetMapping("/threads/practitioner/{practitionerId}")
    public ResponseEntity<List<MessageThreadDTO>> threadsForPractitioner(@PathVariable int practitionerId) {
        return ResponseEntity.ok(messagingService.getThreadsForPractitioner(practitionerId));
    }

    @GetMapping("/thread/{threadId}")
    public ResponseEntity<List<MessageDTO>> messagesInThread(@PathVariable int threadId) {
        return ResponseEntity.ok(messagingService.getMessagesInThread(threadId));
    }
}