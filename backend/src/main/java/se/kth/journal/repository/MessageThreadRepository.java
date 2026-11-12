package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.MessageThread;

import java.util.List;

public interface MessageThreadRepository extends JpaRepository<MessageThread, Integer> {
    List<MessageThread> findByPatient_Id(int patientId);
    List<MessageThread> findByPractitioner_Id(int practitionerId);
}
