package com.testSpring.websocket.user;


import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParticipantService {

    private final ParticipantRepository repository;

    public void saveUser(Participant participant) {
        participant.setStatus(Presence.ONLINE);
        repository.save(participant);
    }

    public void disconnect(Participant participant) {
        var stored = repository.findById(participant.getNickName()).orElse(null);
        if (stored != null) {
            stored.setStatus(Presence.OFFLINE);
            repository.save(stored);
        }
    }

    public List<Participant> findConnectedUsers() {
        return repository.findAllByStatus(Presence.ONLINE);
    }

    public long countConnectedUsers() {
        return repository.countByStatus(Presence.ONLINE);
    }
}
