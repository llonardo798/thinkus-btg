package com.btg.application.service;

import com.btg.domain.model.Transaction;
import com.btg.domain.ports.in.ViewTransactionHistoryUseCase;
import com.btg.domain.ports.out.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionHistoryService implements ViewTransactionHistoryUseCase {

    private final TransactionRepositoryPort transactionRepositoryPort;

    @Override
    public List<Transaction> getHistoryByClientId(String clientId) {
        return transactionRepositoryPort.findByClientId(clientId).stream()
                .sorted(Comparator.comparing(Transaction::getDate).reversed())
                .collect(Collectors.toList());
    }
}
