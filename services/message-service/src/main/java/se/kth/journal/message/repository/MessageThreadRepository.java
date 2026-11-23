package se.kth.journal.message.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.message.entity.MessageThread;

import java.util.List;

public interface MessageThreadRepository extends JpaRepository<MessageThread, Integer> {
    List<MessageThread> findByPatientId(int patientId);

    List<MessageThread> findByPractitionerId(int practitionerId);
}
