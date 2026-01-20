package com.jpmc.midascore.component;

import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;

@Component
public class DatabaseConduit {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    public DatabaseConduit(UserRepository userRepository, TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.restTemplate = new RestTemplate();
    }

    public void save(UserRecord userRecord) {
        userRepository.save(userRecord);
    }

    public void save(TransactionRecord transactionRecord) {
        transactionRepository.save(transactionRecord);

        try {
            IncentiveResponse response = restTemplate.postForObject(
                    INCENTIVE_API_URL, transactionRecord, IncentiveResponse.class
            );

            if (response != null && response.getAmount() >= 0) {
                double incentive = response.getAmount();

                Optional<UserRecord> recipientOpt = userRepository.findById(transactionRecord.getRecipientId());
                recipientOpt.ifPresent(recipient -> {
                    recipient.deposit(incentive);
                    userRepository.save(recipient);

                    if ("wilbur".equalsIgnoreCase(recipient.getUsername())) {
                        System.out.println("💰 Wilbur's balance: " + recipient.getBalance());
                    }
                });

                transactionRecord.setIncentive(incentive);
                transactionRepository.save(transactionRecord);
            }

        } catch (Exception e) {
            System.out.println("⚠️ Incentive API error: " + e.getMessage());
        }
    }

    public Optional<UserRecord> findUserById(Long id) {
        return userRepository.findById(id);
    }

    static class IncentiveResponse {
        private double amount;
        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
    }
}
