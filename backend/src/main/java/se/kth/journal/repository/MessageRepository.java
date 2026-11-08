package se.kth.journal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.kth.journal.entity.Message;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Integer> {
    // Alla meddelanden där användaren är avsändare eller mottagare, äldst först
    List<Message> findBySender_IdOrRecipient_IdOrderBySentAtAsc(int senderId, int recipientId);

    boolean existsBySender_IdAndRecipient_Id(int senderId, int recipientId);
}
