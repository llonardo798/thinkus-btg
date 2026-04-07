package com.btg.application.service;

import com.btg.domain.exception.InsufficientBalanceException;
import com.btg.domain.exception.MinimumAmountNotMetException;
import com.btg.domain.model.Client;
import com.btg.domain.model.Fund;
import com.btg.domain.model.NotificationType;
import com.btg.domain.model.Transaction;
import com.btg.domain.ports.out.ClientRepositoryPort;
import com.btg.domain.ports.out.FundRepositoryPort;
import com.btg.domain.ports.out.NotificationPort;
import com.btg.domain.ports.out.TransactionRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private ClientRepositoryPort clientRepositoryPort;
    @Mock
    private FundRepositoryPort fundRepositoryPort;
    @Mock
    private TransactionRepositoryPort transactionRepositoryPort;
    @Mock
    private NotificationPort notificationPort;

    @InjectMocks
    private SubscriptionService subscriptionService;

    private Client mockClient;
    private Fund mockFund;

    @BeforeEach
    void setUp() {
        mockClient = Client.builder()
                .id("1")
                .name("Test Client")
                .balance(new BigDecimal("500000"))
                .notificationPreference(NotificationType.EMAIL)
                .subscribedFunds(new ArrayList<>())
                .build();

        mockFund = Fund.builder()
                .id("1")
                .name("FPV_BTG_PACTUAL_RECAUDADORA")
                .minimumAmount(new BigDecimal("75000"))
                .category("FPV")
                .build();
    }

    @Test
    void subscribe_Success() {
        // Arrange
        when(clientRepositoryPort.findById("1")).thenReturn(Optional.of(mockClient));
        when(fundRepositoryPort.findById("1")).thenReturn(Optional.of(mockFund));

        // Act
        subscriptionService.subscribe("1", "1", new BigDecimal("75000"));

        // Assert
        assertEquals(new BigDecimal("425000"), mockClient.getBalance());
        assertTrue(mockClient.getSubscribedFunds().contains("1"));
        verify(clientRepositoryPort).save(mockClient);
        verify(transactionRepositoryPort).save(any(Transaction.class));
        verify(notificationPort).sendNotification(eq(mockClient), anyString());
    }

    @Test
    void subscribe_InsufficientBalance_ThrowsException() {
        // Arrange
        mockClient.setBalance(new BigDecimal("50000")); // Balance lower than minimum
        when(clientRepositoryPort.findById("1")).thenReturn(Optional.of(mockClient));
        when(fundRepositoryPort.findById("1")).thenReturn(Optional.of(mockFund));

        // Act & Assert
        InsufficientBalanceException exception = assertThrows(InsufficientBalanceException.class, () -> {
            subscriptionService.subscribe("1", "1", new BigDecimal("75000"));
        });

        assertEquals("No tiene saldo disponible para vincularse al fondo FPV_BTG_PACTUAL_RECAUDADORA", exception.getMessage());
        verify(clientRepositoryPort, never()).save(any());
    }

    @Test
    void subscribe_MinimumAmountNotMet_ThrowsException() {
        // Arrange
        when(clientRepositoryPort.findById("1")).thenReturn(Optional.of(mockClient));
        when(fundRepositoryPort.findById("1")).thenReturn(Optional.of(mockFund));

        // Act & Assert
        assertThrows(MinimumAmountNotMetException.class, () -> {
            subscriptionService.subscribe("1", "1", new BigDecimal("10000"));
        });
    }

    @Test
    void cancelSubscription_Success() {
        // Arrange
        mockClient.getSubscribedFunds().add("1");
        mockClient.setBalance(new BigDecimal("425000"));
        when(clientRepositoryPort.findById("1")).thenReturn(Optional.of(mockClient));
        when(fundRepositoryPort.findById("1")).thenReturn(Optional.of(mockFund));
        
        // Mock a previous opening transaction to find the amount to return
        Transaction openingTx = Transaction.builder()
                .fundId("1")
                .amount(new BigDecimal("75000"))
                .type(com.btg.domain.model.TransactionType.OPENING)
                .build();
        when(transactionRepositoryPort.findByClientId("1")).thenReturn(java.util.List.of(openingTx));

        // Act
        subscriptionService.cancelSubscription("1", "1");

        // Assert
        assertEquals(new BigDecimal("500000"), mockClient.getBalance());
        assertFalse(mockClient.getSubscribedFunds().contains("1"));
        verify(clientRepositoryPort).save(mockClient);
        verify(transactionRepositoryPort).save(any(Transaction.class));
    }
}
