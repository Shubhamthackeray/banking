package com.bankapp.saga.messaging;

import com.bankapp.saga.service.SagaOrchestratorService;
import com.bankapp.common.events.TransactionCompletedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class SagaEventListener {

    @Autowired
    private SagaOrchestratorService sagaOrchestratorService;

    @Bean
    public Consumer<TransactionCompletedEvent> handleTransactionCompleted() {
        return event -> {
            sagaOrchestratorService.handleTransactionCompleted(
                event.getSagaId(),
                event.getAccountId(),
                event.getTransactionId(),
                event.isSuccessful()
            );
        };
    }
}