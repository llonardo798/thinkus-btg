package com.btg.domain.ports.in;

import com.btg.domain.model.Transaction;
import java.util.List;

public interface ViewTransactionHistoryUseCase {
    List<Transaction> getHistoryByClientId(String clientId);
}
