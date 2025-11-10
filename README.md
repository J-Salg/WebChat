<h1 align="center">Chat Labs</h1>
<p align="center">A lightweight real-time WebSocket chat built with Spring Boot.</p>

---


## Features

* Real-time private messaging (STOMP over SockJS).
* Presence tracking (online/offline) with dynamic roster.
* Message history per peer.
* Theme selector (Blue Tiles, XP Luna, MSN, Neon Grid, Win98 Teal). 
* Zero client frameworks: plain HTML/CSS/JS served by Spring Boot.
* Docker Compose stack for MongoDB + mongo-express.

## Tech Stack

| Layer        | Technology                                           |
|--------------|-------------------------------------------------------|
| Backend      | Spring Boot, Spring WebSocket (STOMP over SockJS)     |
| Messaging    | Simple Broker (in-memory)                             |
| Persistence  | MongoDB (Spring Data MongoDB)                          |
| Client UI    | Static HTML/CSS/JS (vanilla) served by Spring Boot    |
| Dev/Infra    | Docker Compose (Mongo + mongo-express)                |


## Project Structure (Key Parts)

```
src/main/java/com/testSpring/websocket/
  WebsocketApplication.java      -> Spring Boot entry point
  chat/                          -> Direct messaging (entities, repo, service, controller)
  chatroom/                      -> Conversation aggregation & history
  config/                        -> WebSocket + static resource configuration
  user/                          -> Participants, presence state & REST endpoints

src/main/resources/
  application.yml                -> App & Mongo configuration
  static/
    index.html                   -> Single-page UI (login + chat)
    css/main.css                 -> Themes & layout styles
    js/main.js                   -> Client logic: connect, subscribe, roster, history
```

## Screenshots

<div align="center">
  <img src="./docs/screenshots/Chat.png" alt="Login" width="460" style="max-width:100%; margin: 0 6px 12px;" />
  <img src="./docs/screenshots/Chat_1.png" alt="Chat" width="460" style="max-width:100%; margin: 0 6px 12px;" />
  <img src="./docs/screenshots/Login.png" alt="Chat Alt" width="460" style="max-width:100%; margin: 0 6px 12px;" />
</div>