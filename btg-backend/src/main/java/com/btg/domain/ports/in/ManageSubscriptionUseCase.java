package com.btg.domain.ports.in;

import java.math.BigDecimal;

public interface ManageSubscriptionUseCase {
    void subscribe(String clientId, String fundId, BigDecimal amount);
    void cancelSubscription(String clientId, String fundId);
}
