package com.chat;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ChatPublisher {

    private Channel channel;
    private Gson gson;
    private String room;
    private SimpleDateFormat sdf;

    public ChatPublisher(String host, int port, String room) throws Exception {
        channel = RabbitConnection.getChannel(host, port);
        gson = new Gson();
        this.room = room;
        this.sdf = new SimpleDateFormat("HH:mm:ss");
    }

    public void sendMessage(String username, String text, MessageType type, String recipient) throws Exception {
        String timestamp = sdf.format(new Date());
        Message message = new Message(username, room, text, timestamp, type, recipient);
        String json = gson.toJson(message);

        String routingKey = "room." + room;
        if (type == MessageType.DIRECT_MESSAGE && recipient != null) {
            routingKey = "user." + recipient;
        }

        channel.basicPublish(
                RabbitConnection.getExchangeName(),
                routingKey,
                null,
                json.getBytes("UTF-8")
        );
    }

    public void sendChat(String username, String text) throws Exception {
        sendMessage(username, text, MessageType.CHAT, null);
    }

    public void sendJoin(String username) throws Exception {
        sendMessage(username, username + " has joined the room.", MessageType.JOIN, null);
    }

    public void sendLeave(String username) throws Exception {
        sendMessage(username, username + " has left the room.", MessageType.LEAVE, null);
    }

    public void sendDirectMessage(String username, String text, String recipient) throws Exception {
        sendMessage(username, text, MessageType.DIRECT_MESSAGE, recipient);
    }
}