package com.bankapp.transaction.messaging;

import com.bankapp.transaction.service.TransactionService;
import com.bankapp.common.events.TransactionCompletedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class TransactionEventListener {

    @Autowired
    private TransactionService transactionService;

    @Bean
    public Consumer<TransactionCompletedEvent> processTransactionCompleted() {
        return event -> {
            transactionService.markTransactionCompleted(
                event.getSagaId(), 
                event.getAccountId(), 
                event.isSuccessful()
            );
        };
    }
}