package com.testSpring.websocket.chatroom;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ConversationRepository extends MongoRepository<Conversation, String> {
    Optional<Conversation> findBySenderIdAndRecipientId(String senderId, String recipientId);
}
