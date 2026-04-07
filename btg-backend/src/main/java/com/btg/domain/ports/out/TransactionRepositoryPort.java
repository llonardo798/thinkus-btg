package com.btg.domain.ports.out;

import com.btg.domain.model.Transaction;
import java.util.List;

public interface TransactionRepositoryPort {
    Transaction save(Transaction transaction);
    List<Transaction> findByClientId(String clientId);
}
