package se.kth.journal.message.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.kth.journal.message.dto.CreateMessageThreadDTO;
import se.kth.journal.message.dto.MessageDTO;
import se.kth.journal.message.dto.MessageThreadDTO;
import se.kth.journal.message.dto.SendMessageDTO;
import se.kth.journal.message.entity.Message;
import se.kth.journal.message.entity.MessageThread;
import se.kth.journal.message.repository.MessageRepository;
import se.kth.journal.message.repository.MessageThreadRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessagingService {
    private final MessageRepository messageRepository;
    private final MessageThreadRepository messageThreadRepository;

    @Transactional
    public int createThread(CreateMessageThreadDTO dto) {
        MessageThread thread = new MessageThread();
        thread.setPatientId(dto.getPatientId());
        thread.setPractitionerId(dto.getPractitionerId());
        thread.setSubject(dto.getSubject());
        messageThreadRepository.save(thread);
        return thread.getId();
    }

    @Transactional
    public int sendMessage(SendMessageDTO dto) {
        String content = "";
        if (dto.getContent() != null) {
            content = dto.getContent().trim();
        }
        if (content.isEmpty()) {
            throw new IllegalArgumentException("Meddelandet är tomt");
        }

        MessageThread thread = messageThreadRepository.findById(dto.getThreadId()).orElseThrow();

        Message message = new Message();
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setThread(thread);
        message.setSenderId(dto.getSenderId());
        messageRepository.save(message);
        return message.getId();
    }

    public List<MessageThreadDTO> getThreadsForPatient(int patientId) {
        List<MessageThreadDTO> result = new ArrayList<>();
        for (MessageThread thread : messageThreadRepository.findByPatientId(patientId)) {
            result.add(toThreadDto(thread));
        }
        return result;
    }

    public List<MessageThreadDTO> getThreadsForPractitioner(int practitionerId) {
        List<MessageThreadDTO> result = new ArrayList<>();
        for (MessageThread thread : messageThreadRepository.findByPractitionerId(practitionerId)) {
            result.add(toThreadDto(thread));
        }
        return result;
    }

    public List<MessageDTO> getMessagesInThread(int threadId) {
        List<MessageDTO> result = new ArrayList<>();
        for (Message message : messageRepository.findByThread_IdOrderBySentAtAsc(threadId)) {
            result.add(toMessageDto(message));
        }
        return result;
    }

    private MessageThreadDTO toThreadDto(MessageThread thread) {
        MessageThreadDTO dto = new MessageThreadDTO();
        dto.setId(thread.getId());
        dto.setSubject(thread.getSubject());
        dto.setPatientId(thread.getPatientId());
        dto.setPractitionerId(thread.getPractitionerId());
        return dto;
    }

    private MessageDTO toMessageDto(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSentAt(message.getSentAt());
        dto.setThreadId(message.getThread().getId());
        dto.setSenderId(message.getSenderId());
        return dto;
    }
}