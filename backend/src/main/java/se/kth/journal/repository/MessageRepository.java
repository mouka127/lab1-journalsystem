package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Message;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findByThread_IdOrderBySentAtAsc(int threadId);
}
