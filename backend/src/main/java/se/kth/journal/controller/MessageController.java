package se.kth.journal.controller;

import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.kth.journal.dto.MessageDTO;
import se.kth.journal.dto.SendMessageDTO;
import se.kth.journal.service.MessagingService;

import java.util.List;
import java.util.NoSuchElementException;

@CrossOrigin
@RestController
@RequiredArgsConstructor
@RequestMapping("api/messages")
public class MessageController {
    private final MessagingService messagingService;

    @PostMapping("/send")
    public ResponseEntity<Integer> send(@RequestBody SendMessageDTO dto){
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(messagingService.sendMessage(dto));
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<MessageDTO>> getMessages(@PathVariable int userId){
        try {
            return ResponseEntity.ok(messagingService.getMessagesForUser(userId));
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<Void> markRead(@PathVariable int id, @RequestParam int userId){
        try {
            messagingService.markAsRead(id, userId);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e){
            return ResponseEntity.badRequest().build();
        } catch (NoSuchElementException e){
            return ResponseEntity.notFound().build();
        }
    }

}
