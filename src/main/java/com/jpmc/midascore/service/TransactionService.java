package com.jpmc.midascore.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.jpmc.midascore.component.DatabaseConduit;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;

@Service
public class TransactionService {

    private final DatabaseConduit databaseConduit;

    public TransactionService(DatabaseConduit databaseConduit) {
        this.databaseConduit = databaseConduit;
    }

    public void processTransaction(Transaction transaction) {

        Optional<UserRecord> senderOpt = databaseConduit.findUserById(transaction.getSenderId());
        Optional<UserRecord> recipientOpt = databaseConduit.findUserById(transaction.getRecipientId());

        if (senderOpt.isEmpty() || recipientOpt.isEmpty()) {
            System.out.println(" Invalid sender or recipient, skipping transaction.");
            return;
        }

        UserRecord sender = senderOpt.get();
        UserRecord recipient = recipientOpt.get();

        if (sender.getBalance() < transaction.getAmount()) {
            System.out.println(" Sender balance insufficient, skipping transaction.");
            return;
        }

        sender.withdraw(transaction.getAmount());
        recipient.deposit(transaction.getAmount());

        databaseConduit.save(sender);
        databaseConduit.save(recipient);

        TransactionRecord record = new TransactionRecord();
        record.setSender(sender);
        record.setRecipient(recipient);
        record.setAmount(transaction.getAmount());
        databaseConduit.save(record);

        System.out.println("Transaction processed: " + transaction);

        if (sender.getUsername().equalsIgnoreCase("waldorf")) {
            System.out.println("Waldorf balance (sender): " + Math.floor(sender.getBalance()));
        }
        if (recipient.getUsername().equalsIgnoreCase("waldorf")) {
            System.out.println("Waldorf balance (recipient): " + Math.floor(recipient.getBalance()));
        }
    }
}
