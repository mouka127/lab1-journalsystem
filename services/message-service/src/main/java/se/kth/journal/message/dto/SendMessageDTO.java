package se.kth.journal.message.dto;

import lombok.Data;

@Data
public class SendMessageDTO {
    private int senderId;
    private int threadId;
    private String content;
}
