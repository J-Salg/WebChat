package com.testSpring.websocket.user;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface ParticipantRepository extends MongoRepository<Participant, String> {
    List<Participant> findAllByStatus(Presence status);
    long countByStatus(Presence status);
}
