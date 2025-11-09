package com.testSpring.websocket.chat;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface DirectMessageRepository extends MongoRepository<DirectMessage, String> {
    List<DirectMessage> findByChatId(String chatId);
}
