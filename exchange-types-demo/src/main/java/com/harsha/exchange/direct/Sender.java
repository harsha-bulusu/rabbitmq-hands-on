package com.harsha.exchange.direct;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

public class Sender {

    public static void main(String[] args) {
        ConnectionFactory connectionFactory = new ConnectionFactory();
        connectionFactory.setHost("localhost");

        try (Connection connection = connectionFactory.newConnection();
             Channel channel = connection.createChannel();
        ) {
            final String EXCHANGE_NAME = "tasks";
            final String ROUTING_KEY = "high";
            channel.exchangeDeclare(EXCHANGE_NAME, "direct");
            String task = "download and validate reports"; // message
            channel.basicPublish(EXCHANGE_NAME, ROUTING_KEY, null, task.getBytes());
            System.out.println("message published");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
