package se.kth.journal.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import se.kth.journal.dto.*;
import se.kth.journal.entity.*;
import se.kth.journal.repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class MessagingService {

    private final MessageRepository messageRepository;
    private final MessageThreadRepository messageThreadRepository;
    private final PatientRepository patientRepository;
    private final PractitionerRepository practitionerRepository;
    private final UserRepository userRepository;

    @Transactional
    public int createThread(CreateMessageThreadDTO dto) {
        Patient patient = patientRepository.findById(dto.getPatientId()).orElse(null);
        Practitioner practitioner = practitionerRepository.findById(dto.getPractitionerId()).orElse(null);

        if (patient == null || practitioner == null) {
            throw new NoSuchElementException("Patient eller practitioner finns inte");
        }

        MessageThread thread = new MessageThread();
        thread.setPatient(patient);
        thread.setPractitioner(practitioner);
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

        MessageThread thread = messageThreadRepository.findById(dto.getThreadId()).orElse(null);
        User sender = userRepository.findById(dto.getSenderId()).orElse(null);

        if (thread == null || sender == null) {
            throw new NoSuchElementException("Tråd eller avsändare finns inte");
        }

        Message message = new Message();
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setThread(thread);
        message.setSender(sender);
        messageRepository.save(message);

        return message.getId();
    }

    public List<MessageThreadDTO> getThreadsForPatient(int patientId) {
        List<MessageThread> threads = messageThreadRepository.findByPatient_Id(patientId);
        List<MessageThreadDTO> result = new ArrayList<>();
        for (int i = 0; i < threads.size(); i++) {
            result.add(Mapper.fromMessageThreadToDTO(threads.get(i)));
        }
        return result;
    }

    public List<MessageThreadDTO> getThreadsForPractitioner(int practitionerId) {
        List<MessageThread> threads = messageThreadRepository.findByPractitioner_Id(practitionerId);
        List<MessageThreadDTO> result = new ArrayList<>();
        for (int i = 0; i < threads.size(); i++) {
            result.add(Mapper.fromMessageThreadToDTO(threads.get(i)));
        }
        return result;
    }

    public List<MessageDTO> getMessagesInThread(int threadId) {
        List<Message> messages = messageRepository.findByThread_IdOrderBySentAtAsc(threadId);
        List<MessageDTO> result = new ArrayList<>();
        for (int i = 0; i < messages.size(); i++) {
            result.add(Mapper.fromMessageToDTO(messages.get(i)));
        }
        return result;
    }
}