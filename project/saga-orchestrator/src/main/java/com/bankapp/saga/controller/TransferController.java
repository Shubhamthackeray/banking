package com.bankapp.saga.controller;

import com.bankapp.saga.entity.SagaState;
import com.bankapp.saga.service.SagaOrchestratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    @Autowired
    private SagaOrchestratorService sagaOrchestratorService;

    @PostMapping
    public ResponseEntity<TransferResponse> initiateTransfer(@RequestBody TransferRequest request) {
        String sagaId = sagaOrchestratorService.initiateTransfer(
            request.getFromAccountId(),
            request.getToAccountId(),
            request.getAmount(),
            request.getDescription()
        );
        
        return ResponseEntity.ok(new TransferResponse(sagaId, "Transfer initiated"));
    }

    @GetMapping
    public List<SagaState> getAllTransfers() {
        return sagaOrchestratorService.getAllSagas();
    }

    @GetMapping("/{sagaId}")
    public ResponseEntity<SagaState> getTransferStatus(@PathVariable String sagaId) {
        Optional<SagaState> sagaState = sagaOrchestratorService.getSagaById(sagaId);
        return sagaState.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    public static class TransferRequest {
        private String fromAccountId;
        private String toAccountId;
        private BigDecimal amount;
        private String description;

        // Getters and Setters
        public String getFromAccountId() { return fromAccountId; }
        public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }
        public String getToAccountId() { return toAccountId; }
        public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class TransferResponse {
        private String sagaId;
        private String message;

        public TransferResponse(String sagaId, String message) {
            this.sagaId = sagaId;
            this.message = message;
        }

        // Getters and Setters
        public String getSagaId() { return sagaId; }
        public void setSagaId(String sagaId) { this.sagaId = sagaId; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}