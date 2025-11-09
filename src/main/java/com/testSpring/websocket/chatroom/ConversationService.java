package com.testSpring.websocket.chatroom;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;

    public Optional<String> getConversationId(
            String senderId,
            String recipientId,
            boolean createIfMissing
    ) {
        return conversationRepository
                .findBySenderIdAndRecipientId(senderId, recipientId)
                .map(Conversation::getChatId)
                .or(() -> {
                    if (createIfMissing) {
                        var chatId = createConversationId(senderId, recipientId);
                        return Optional.of(chatId);
                    }

                    return Optional.empty();
                });
    }

    private String createConversationId(String senderId, String recipientId) {
        var chatId = String.format("%s_%s", senderId, recipientId);

        Conversation senderRecipient = Conversation
                .builder()
                .chatId(chatId)
                .senderId(senderId)
                .recipientId(recipientId)
                .build();

        Conversation recipientSender = Conversation
                .builder()
                .chatId(chatId)
                .senderId(recipientId)
                .recipientId(senderId)
                .build();

        conversationRepository.save(senderRecipient);
        conversationRepository.save(recipientSender);

        return chatId;
    }
}
