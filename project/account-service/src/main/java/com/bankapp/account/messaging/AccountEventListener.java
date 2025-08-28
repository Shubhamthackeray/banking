package com.bankapp.account.messaging;

import com.bankapp.account.service.AccountService;
import com.bankapp.common.events.DebitAccountEvent;
import com.bankapp.common.events.CreditAccountEvent;
import com.bankapp.common.events.TransactionCompletedEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

@Component
public class AccountEventListener {

    @Autowired
    private AccountService accountService;

    @Autowired
    private StreamBridge streamBridge;

    @Bean
    public Consumer<DebitAccountEvent> processDebitAccount() {
        return event -> {
            boolean success = accountService.debitAccount(event.getAccountId(), event.getAmount());
            TransactionCompletedEvent completedEvent = new TransactionCompletedEvent(
                event.getSagaId(),
                event.getAccountId(),
                "DEBIT_" + event.getSagaId(),
                success
            );
            streamBridge.send("transaction-completed-out", completedEvent);
        };
    }

    @Bean
    public Consumer<CreditAccountEvent> processCreditAccount() {
        return event -> {
            boolean success = accountService.creditAccount(event.getAccountId(), event.getAmount());
            TransactionCompletedEvent completedEvent = new TransactionCompletedEvent(
                event.getSagaId(),
                event.getAccountId(),
                "CREDIT_" + event.getSagaId(),
                success
            );
            streamBridge.send("transaction-completed-out", completedEvent);
        };
    }
}