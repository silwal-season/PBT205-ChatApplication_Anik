package com.chat;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.DeliverCallback;

public class ChatConsumer {

    private Channel channel;
    private Gson gson;
    private String username;
    private String room;
    private MessageListener listener;

    public ChatConsumer(String host, int port, String username, String room, MessageListener listener) throws Exception {
        channel = RabbitConnection.getChannel(host, port);
        gson = new Gson();
        this.username = username;
        this.room = room;
        this.listener = listener;
    }

    public void startListening() throws Exception {

        String queueName = channel.queueDeclare().getQueue();

        // Bind for room broadcasts
        channel.queueBind(
                queueName,
                RabbitConnection.getExchangeName(),
                "room." + room
        );

        // Bind for direct private messages
        channel.queueBind(
                queueName,
                RabbitConnection.getExchangeName(),
                "user." + username
        );

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {

            String json = new String(delivery.getBody(), "UTF-8");
            Message message = gson.fromJson(json, Message.class);

            // Forward the structured message to the listener
            listener.onMessage(message);
        };

        channel.basicConsume(
                queueName,
                true,
                deliverCallback,
                consumerTag -> {
                }
        );
    }
}