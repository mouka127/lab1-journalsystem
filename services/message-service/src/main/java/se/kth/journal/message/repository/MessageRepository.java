package se.kth.journal.message.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.message.entity.Message;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    List<Message> findByThread_IdOrderBySentAtAsc(int threadId);
}
