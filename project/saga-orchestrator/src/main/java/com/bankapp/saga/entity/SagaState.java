package com.bankapp.saga.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "saga_states")
public class SagaState {
    @Id
    private String sagaId;
    
    @Column(nullable = false)
    private String fromAccountId;
    
    @Column(nullable = false)
    private String toAccountId;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    
    private String description;
    
    @Enumerated(EnumType.STRING)
    private SagaStatus status;
    
    @Enumerated(EnumType.STRING)
    private SagaStep currentStep;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    private boolean debitCompleted;
    private boolean creditCompleted;
    private boolean debitSuccessful;
    private boolean creditSuccessful;

    public SagaState() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = SagaStatus.STARTED;
        this.currentStep = SagaStep.DEBIT_ACCOUNT;
    }

    public SagaState(String sagaId, String fromAccountId, String toAccountId, 
                    BigDecimal amount, String description) {
        this();
        this.sagaId = sagaId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.description = description;
    }

    // Getters and Setters
    public String getSagaId() { return sagaId; }
    public void setSagaId(String sagaId) { this.sagaId = sagaId; }
    public String getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }
    public String getToAccountId() { return toAccountId; }
    public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public SagaStatus getStatus() { return status; }
    public void setStatus(SagaStatus status) { 
        this.status = status; 
        this.updatedAt = LocalDateTime.now();
    }
    public SagaStep getCurrentStep() { return currentStep; }
    public void setCurrentStep(SagaStep currentStep) { this.currentStep = currentStep; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public boolean isDebitCompleted() { return debitCompleted; }
    public void setDebitCompleted(boolean debitCompleted) { this.debitCompleted = debitCompleted; }
    public boolean isCreditCompleted() { return creditCompleted; }
    public void setCreditCompleted(boolean creditCompleted) { this.creditCompleted = creditCompleted; }
    public boolean isDebitSuccessful() { return debitSuccessful; }
    public void setDebitSuccessful(boolean debitSuccessful) { this.debitSuccessful = debitSuccessful; }
    public boolean isCreditSuccessful() { return creditSuccessful; }
    public void setCreditSuccessful(boolean creditSuccessful) { this.creditSuccessful = creditSuccessful; }

    public enum SagaStatus {
        STARTED, COMPLETED, FAILED, COMPENSATING, COMPENSATED
    }

    public enum SagaStep {
        DEBIT_ACCOUNT, CREDIT_ACCOUNT, COMPLETED
    }
}