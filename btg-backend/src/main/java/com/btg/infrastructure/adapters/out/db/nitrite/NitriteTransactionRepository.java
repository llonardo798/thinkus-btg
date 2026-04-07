package com.btg.infrastructure.adapters.out.db.nitrite;

import com.btg.domain.model.Transaction;
import com.btg.domain.ports.out.TransactionRepositoryPort;
import org.dizitart.no2.Nitrite;
import org.dizitart.no2.objects.ObjectRepository;
import org.dizitart.no2.objects.filters.ObjectFilters;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NitriteTransactionRepository implements TransactionRepositoryPort {

    private final ObjectRepository<Transaction> repository;

    public NitriteTransactionRepository(Nitrite db) {
        this.repository = db.getRepository(Transaction.class);
    }

    @Override
    public Transaction save(Transaction transaction) {
        repository.insert(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByClientId(String clientId) {
        return repository.find(ObjectFilters.eq("clientId", clientId)).toList();
    }
}
