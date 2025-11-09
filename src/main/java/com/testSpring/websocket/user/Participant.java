package com.testSpring.websocket.user;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Document
public class Participant {
    @Id
    private String nickName;
    private String fullName;
    private Presence status;
}
