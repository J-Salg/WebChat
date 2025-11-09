package com.testSpring.websocket.chat;

import com.testSpring.websocket.chatroom.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final DirectMessageRepository repository;
    private final ConversationService conversationService;

    public DirectMessage save(DirectMessage message) {
        var chatId = conversationService
                .getConversationId(message.getSenderId(), message.getRecipientId(), true)
                .orElseThrow();
        message.setChatId(chatId);
        repository.save(message);
        return message;
    }

    public List<DirectMessage> findConversation(String senderId, String recipientId) {
        var chatId = conversationService.getConversationId(senderId, recipientId, false);
        return chatId.map(repository::findByChatId).orElse(new ArrayList<>());
    }
}
