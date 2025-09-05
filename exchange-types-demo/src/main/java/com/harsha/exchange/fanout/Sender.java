package com.harsha.exchange.fanout;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.nio.charset.StandardCharsets;

public class Sender {
    public static void main(String[] args) {
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost("localhost");

        try (Connection connection = connectionFactory.newConnection();
             Channel channel = connection.createChannel();
        ) {
            final String EXCHANGE_NAME = "config_change_broadcast";
//            channel.exchangeDeclare(EXCHANGE_NAME, "fanout");
            String message = "config update";
            channel.basicPublish(EXCHANGE_NAME, "", null,  message.getBytes(StandardCharsets.UTF_8));
            System.out.println("message published");
        } catch (Exception ex) {}
    }
}
