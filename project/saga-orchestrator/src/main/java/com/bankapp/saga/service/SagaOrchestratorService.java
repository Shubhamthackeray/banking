package com.bankapp.saga.service;

import com.bankapp.saga.entity.SagaState;
import com.bankapp.saga.repository.SagaStateRepository;
import com.bankapp.common.events.DebitAccountEvent;
import com.bankapp.common.events.CreditAccountEvent;
import com.bankapp.common.events.TransferRequestEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SagaOrchestratorService {

    @Autowired
    private SagaStateRepository sagaStateRepository;

    @Autowired
    private StreamBridge streamBridge;

    @Transactional
    public String initiateTransfer(String fromAccountId, String toAccountId, 
                                  BigDecimal amount, String description) {
        String sagaId = UUID.randomUUID().toString();
        
        SagaState sagaState = new SagaState(sagaId, fromAccountId, toAccountId, amount, description);
        sagaStateRepository.save(sagaState);

        // Start the saga by debiting the from account
        DebitAccountEvent debitEvent = new DebitAccountEvent(sagaId, fromAccountId, amount, description);
        streamBridge.send("debit-account-out", debitEvent);

        return sagaId;
    }

    @Transactional
    public void handleTransactionCompleted(String sagaId, String accountId, 
                                         String transactionId, boolean successful) {
        Optional<SagaState> sagaStateOpt = sagaStateRepository.findById(sagaId);
        if (sagaStateOpt.isEmpty()) {
            return;
        }

        SagaState sagaState = sagaStateOpt.get();

        if (accountId.equals(sagaState.getFromAccountId())) {
            // Debit completed
            sagaState.setDebitCompleted(true);
            sagaState.setDebitSuccessful(successful);

            if (successful) {
                // Proceed to credit the to account
                sagaState.setCurrentStep(SagaState.SagaStep.CREDIT_ACCOUNT);
                CreditAccountEvent creditEvent = new CreditAccountEvent(
                    sagaId, sagaState.getToAccountId(), sagaState.getAmount(), sagaState.getDescription()
                );
                streamBridge.send("credit-account-out", creditEvent);
            } else {
                // Debit failed, mark saga as failed
                sagaState.setStatus(SagaState.SagaStatus.FAILED);
            }
        } else if (accountId.equals(sagaState.getToAccountId())) {
            // Credit completed
            sagaState.setCreditCompleted(true);
            sagaState.setCreditSuccessful(successful);

            if (successful && sagaState.isDebitSuccessful()) {
                // Both operations successful
                sagaState.setStatus(SagaState.SagaStatus.COMPLETED);
                sagaState.setCurrentStep(SagaState.SagaStep.COMPLETED);
            } else {
                // Credit failed, need to compensate (reverse the debit)
                sagaState.setStatus(SagaState.SagaStatus.COMPENSATING);
                CreditAccountEvent compensationEvent = new CreditAccountEvent(
                    sagaId, sagaState.getFromAccountId(), sagaState.getAmount(), 
                    "Compensation for failed transfer: " + sagaState.getDescription()
                );
                streamBridge.send("credit-account-out", compensationEvent);
            }
        }

        sagaStateRepository.save(sagaState);
    }

    public List<SagaState> getAllSagas() {
        return sagaStateRepository.findAll();
    }

    public Optional<SagaState> getSagaById(String sagaId) {
        return sagaStateRepository.findById(sagaId);
    }
}