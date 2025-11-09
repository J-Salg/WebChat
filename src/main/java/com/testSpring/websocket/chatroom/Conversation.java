package com.testSpring.websocket.chatroom;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document
@CompoundIndexes({
    @CompoundIndex(name = "unique_sender_recipient", def = "{ 'senderId': 1, 'recipientId': 1 }", unique = true)
})
public class Conversation {
    @Id
    private String id;
    private String chatId;
    private String senderId;
    private String recipientId;
}
