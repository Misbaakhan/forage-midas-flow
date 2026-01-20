package com.jpmc.midascore.foundation;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.jpmc.midascore.service.TransactionService;

@Service
public class TransactionListener {

    private final TransactionService transactionService;

    public TransactionListener(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @KafkaListener(topics = "${kafka.topic.name}", groupId = "midas-core-group")
    public void listen(Transaction transaction) {
        System.out.println("✅ Received transaction: " + transaction);
        transactionService.processTransaction(transaction);
    }
}
