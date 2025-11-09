package com.testSpring.websocket.user;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PresenceController {

    private final ParticipantService userService;
    private static final Logger log = LoggerFactory.getLogger(PresenceController.class);

    @MessageMapping("/presence.join")
    @SendTo("/feed/all")
    public Participant addUser(
            @Payload Participant participant
    ) {
        userService.saveUser(participant);
        long online = userService.countConnectedUsers();
        log.info("Participants online: {}", online);
        return participant;
    }

    @MessageMapping("/presence.leave")
    @SendTo("/feed/all")
    public Participant disconnectUser(
            @Payload Participant participant
    ) {
        userService.disconnect(participant);
        long online = userService.countConnectedUsers();
        log.info("Participants online: {}", online);
        return participant;
    }

    @GetMapping({"/participants", "/users"})
    public ResponseEntity<List<Participant>> findConnectedParticipants() {
        return ResponseEntity.ok(userService.findConnectedUsers());
    }

    @GetMapping("/participants/count")
    public ResponseEntity<Long> countConnected() {
        return ResponseEntity.ok(userService.countConnectedUsers());
    }
}
