package com.bankapp.account.config;

import com.bankapp.account.entity.Account;
import com.bankapp.account.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private AccountRepository accountRepository;

    @Override
    public void run(String... args) throws Exception {
        // Create sample accounts
        if (accountRepository.count() == 0) {
            Account account1 = new Account("ACC001", "John Doe", new BigDecimal("1000.00"), "SAVINGS");
            Account account2 = new Account("ACC002", "Jane Smith", new BigDecimal("500.00"), "CHECKING");
            Account account3 = new Account("ACC003", "Bob Johnson", new BigDecimal("750.00"), "SAVINGS");
            
            accountRepository.save(account1);
            accountRepository.save(account2);
            accountRepository.save(account3);
            
            System.out.println("Sample accounts created:");
            System.out.println("Account 1: " + account1.getId() + " - " + account1.getAccountHolderName());
            System.out.println("Account 2: " + account2.getId() + " - " + account2.getAccountHolderName());
            System.out.println("Account 3: " + account3.getId() + " - " + account3.getAccountHolderName());
        }
    }
}