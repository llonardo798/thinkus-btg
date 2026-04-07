package com.btg.infrastructure.adapters.in.web;

import com.btg.domain.model.Transaction;
import com.btg.domain.ports.in.ViewTransactionHistoryUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final ViewTransactionHistoryUseCase viewTransactionHistoryUseCase;

    @GetMapping("/{clientId}")
    public ResponseEntity<List<Transaction>> getHistory(@PathVariable String clientId) {
        return ResponseEntity.ok(viewTransactionHistoryUseCase.getHistoryByClientId(clientId));
    }
}
