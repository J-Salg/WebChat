package com.testSpring.websocket.chat;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MessageController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageService messageService;

    @MessageMapping("/direct.send")
    public void processMessage(@Payload DirectMessage message) {
        DirectMessage saved = messageService.save(message);
        messagingTemplate.convertAndSendToUser(
            message.getRecipientId(), "/inbox",
            new MessageSignal(
                    saved.getId(),
                    saved.getSenderId(),
                    saved.getRecipientId(),
                    saved.getContent()
            )
        );
    }

    @GetMapping("/history/{senderId}/{recipientId}")
    public ResponseEntity<List<DirectMessage>> findChatMessages(@PathVariable String senderId,
                                                                @PathVariable String recipientId) {
        return ResponseEntity
                .ok(messageService.findConversation(senderId, recipientId));
    }
}
