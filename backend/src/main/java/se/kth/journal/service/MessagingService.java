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
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Meddelanden mellan patient och läkare/övrig personal.
 * - En patient kan skicka till läkare eller övrig personal och se svaren.
 * - Läkare och övrig personal kan se meddelanden och svara på dem.
 */
@Service
@RequiredArgsConstructor
public class MessagingService {
    private static final int MAX_LENGTH = 2000;

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Transactional
    public int sendMessage(SendMessageDTO dto){
        String content = dto.getContent() == null ? "" : dto.getContent().trim();
        if (content.isEmpty()){
            throw new IllegalArgumentException("Meddelandet är tomt");
        }
        if (content.length() > MAX_LENGTH){
            throw new IllegalArgumentException("Meddelandet är för långt (max " + MAX_LENGTH + " tecken)");
        }
        if (dto.getSenderId() == dto.getRecipientId()){
            throw new IllegalArgumentException("Kan inte skicka till sig själv");
        }

        User sender = userRepository.findById(dto.getSenderId())
                .orElseThrow(() -> new NoSuchElementException("Avsändaren finns inte"));
        User recipient = userRepository.findById(dto.getRecipientId())
                .orElseThrow(() -> new NoSuchElementException("Mottagaren finns inte"));

        if (sender.getRole() == Role.PATIENT){
            // Patienter får bara skriva till läkare eller övrig personal
            if (recipient.getRole() == Role.PATIENT){
                throw new IllegalArgumentException("En patient kan bara skicka till läkare eller personal");
            }
        } else {
            // Läkare/personal svarar på meddelanden: mottagaren måste vara en patient
            // som tidigare har skrivit till just den här avsändaren
            if (recipient.getRole() != Role.PATIENT
                    || !messageRepository.existsBySender_IdAndRecipient_Id(recipient.getId(), sender.getId())){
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

    /** Alla meddelanden som användaren har skickat eller tagit emot, äldst först. */
    public List<MessageDTO> getMessagesForUser(int userId){
        if (!userRepository.existsById(userId)){
            throw new NoSuchElementException("Användaren finns inte");
        }
        return messageRepository.findBySender_IdOrRecipient_IdOrderBySentAtAsc(userId, userId).stream()
                .map(this::toDTO)
                .toList();
    }

    /** Markerar ett meddelande som läst. Bara mottagaren får göra det. */
    @Transactional
    public void markAsRead(int messageId, int userId){
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Meddelandet finns inte"));
        if (message.getRecipient().getId() != userId){
            throw new IllegalArgumentException("Bara mottagaren kan markera som läst");
        }
        if (!message.isRead()){
            message.setRead(true);
            messageRepository.save(message);
        }
    }

    private MessageDTO toDTO(Message m){
        User s = m.getSender();
        User r = m.getRecipient();
        return new MessageDTO(
                m.getId(),
                m.getContent(),
                m.getSentAt(),
                m.isRead(),
                s.getId(), s.getFirstName() + " " + s.getLastName(), s.getRole(),
                r.getId(), r.getFirstName() + " " + r.getLastName(), r.getRole());
    }
}
