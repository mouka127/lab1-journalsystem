package se.kth.journal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendMessageDTO {
    private int senderId;      // userId för avsändaren
    private int recipientId;   // userId för mottagaren
    private String content;
}
