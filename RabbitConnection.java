package com.chat;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class RabbitConnection {

    private static final String EXCHANGE_NAME = "chat_topic_exchange";
    private static Connection connection;
    private static Channel channel;

    public static Channel getChannel(String host, int port) throws Exception {

        if (channel == null || !channel.isOpen()) {

            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(host);
            factory.setPort(port);

            connection = factory.newConnection();
            channel = connection.createChannel();

            // Topic exchange for routing room and private messages
            channel.exchangeDeclare(EXCHANGE_NAME, "topic", true);
        }

        return channel;
    }

    public static String getExchangeName() {
        return EXCHANGE_NAME;
    }

    public static void close() {
        try {
            if (channel != null && channel.isOpen()) {
                channel.close();
            }

            if (connection != null && connection.isOpen()) {
                connection.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}