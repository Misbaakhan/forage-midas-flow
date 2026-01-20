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
        // Fetch sender and recipient from DB
        Optional<UserRecord> senderOpt = databaseConduit.findUserById(transaction.getSenderId());
        Optional<UserRecord> recipientOpt = databaseConduit.findUserById(transaction.getRecipientId());

        if (senderOpt.isEmpty() || recipientOpt.isEmpty()) {
            System.out.println("❌ Invalid sender or recipient, skipping transaction.");
            return; // invalid sender/recipient
        }

        UserRecord sender = senderOpt.get();
        UserRecord recipient = recipientOpt.get();

        // Check sender balance
        if (sender.getBalance() < transaction.getAmount()) {
            System.out.println("❌ Sender balance insufficient, skipping transaction.");
            return; // insufficient funds
        }

        // Process transaction
        sender.withdraw(transaction.getAmount());
        recipient.deposit(transaction.getAmount());

        // Save updated user records
        databaseConduit.save(sender);
        databaseConduit.save(recipient);

        // Save transaction record
        TransactionRecord record = new TransactionRecord();
        record.setSender(sender);
        record.setRecipient(recipient);
        record.setAmount(transaction.getAmount());
        databaseConduit.save(record);

        System.out.println("✅ Transaction processed: " + transaction);

        // 🔹 Print Waldorf balance
        if (sender.getUsername().equalsIgnoreCase("waldorf")) {
            System.out.println("Waldorf balance (sender): " + Math.floor(sender.getBalance()));
        }
        if (recipient.getUsername().equalsIgnoreCase("waldorf")) {
            System.out.println("Waldorf balance (recipient): " + Math.floor(recipient.getBalance()));
        }
    }
}
