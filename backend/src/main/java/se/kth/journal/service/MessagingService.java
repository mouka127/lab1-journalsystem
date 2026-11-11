package se.kth.journal.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.MessageDTO;
import se.kth.journal.dto.SendMessageDTO;
import se.kth.journal.entity.Message;
import se.kth.journal.entity.Role;
import se.kth.journal.entity.User;
import se.kth.journal.repository.MessageRepository;
import se.kth.journal.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class MessagingService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Transactional
    public int sendMessage(SendMessageDTO dto) {
        String content = "";
        if (dto.getContent() != null) {
            content = dto.getContent().trim();
        }

        if (content.isEmpty()) {
            throw new IllegalArgumentException("Meddelandet är tomt");
        }
        if (dto.getSenderId() == dto.getRecipientId()) {
            throw new IllegalArgumentException("Kan inte skicka till sig själv");
        }

        User sender = userRepository.findById(dto.getSenderId()).orElse(null);
        User recipient = userRepository.findById(dto.getRecipientId()).orElse(null);

        if (sender == null || recipient == null) {
            throw new NoSuchElementException("Avsändare eller mottagare finns inte");
        }

        if (sender.getRole() == Role.PATIENT && recipient.getRole() == Role.PATIENT) {
            throw new IllegalArgumentException("En patient kan bara skicka till läkare eller personal");
        }

        if (sender.getRole() != Role.PATIENT) {
            boolean patientWroteBefore = messageRepository.existsBySender_IdAndRecipient_Id(recipient.getId(), sender.getId());
            if (recipient.getRole() != Role.PATIENT || !patientWroteBefore) {
                throw new IllegalArgumentException("Läkare och personal kan bara svara på meddelanden från patienter");
            }
        }

        Message message = new Message();
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setRead(false);
        message.setSender(sender);
        message.setRecipient(recipient);
        messageRepository.save(message);

        return message.getId();
    }

    public List<MessageDTO> getMessagesForUser(int userId) {
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("Användaren finns inte");
        }

        List<Message> messages = messageRepository.findBySender_IdOrRecipient_IdOrderBySentAtAsc(userId, userId);

        List<MessageDTO> dtos = new ArrayList<>();
        for (Message message : messages) {
            dtos.add(Mapper.fromMessageToDTO(message));
        }
        return dtos;
    }

    @Transactional
    public void markAsRead(int messageId, int userId) {
        Message message = messageRepository.findById(messageId).orElse(null);
        if (message == null) {
            throw new NoSuchElementException("Meddelandet finns inte");
        }
        if (message.getRecipient().getId() != userId) {
            throw new IllegalArgumentException("Bara mottagaren kan markera som läst");
        }

        message.setRead(true);
        messageRepository.save(message);
    }
}