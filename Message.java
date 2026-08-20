package com.chat;

public class Message {

    private String username;
    private String room;
    private String message;
    private String timestamp;
    private MessageType type;
    private String recipient;

    public Message() {
    }

    public Message(String username, String room, String message, String timestamp, MessageType type, String recipient) {
        this.username = username;
        this.room = room;
        this.message = message;
        this.timestamp = timestamp;
        this.type = type;
        this.recipient = recipient;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
}