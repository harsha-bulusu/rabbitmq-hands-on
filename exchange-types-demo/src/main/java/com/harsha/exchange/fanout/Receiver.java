package com.harsha.exchange.fanout;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DeliverCallback;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

public class Receiver {

    public static void main(String[] args) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        ConnectionFactory connectionFactory = new ConnectionFactory();
        Connection connection = connectionFactory.newConnection();


        System.out.println("Consumers waiting to read a message");

        final String QUEUE_NAME_PREFIX = "config_broadcast_";
        final String EXCHANGE_NAME = "config_change_broadcast";

        Runnable runnable = () -> {
            String queueName = QUEUE_NAME_PREFIX + Thread.currentThread().getName();
            try {
                // One thread should use one channel. Channels are not thread safe
                // Sharing channel between multiple threads leads to interleaving frames
                Channel channel = connection.createChannel();
                channel.queueDeclare( queueName, false, false, false, null);
                channel.queueBind(queueName, EXCHANGE_NAME, "");
                DeliverCallback callback = (consumerTag, delivery) -> {
                  String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    System.out.println("Message received for: " + Thread.currentThread().getName() + " Message: " + message);
                };
                channel.basicConsume(queueName, true, callback, consumerTag -> {});
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        };

        for (int i = 0;  i < 3; i++) {
            new Thread(runnable).start();
        }

        latch.await();
    }
}
