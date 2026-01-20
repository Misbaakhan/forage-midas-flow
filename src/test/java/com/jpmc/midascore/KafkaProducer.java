package com.jpmc.midascore;

import org.springframework.stereotype.Component;

@Component
public class KafkaProducer {

    public void send(String message) {
        
        System.out.println("Sending message to Kafka: " + message);
    }
}
