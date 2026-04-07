package com.btg.application.service;

import com.btg.domain.exception.ClientNotFoundException;
import com.btg.domain.exception.FundAlreadySubscribedException;
import com.btg.domain.exception.FundNotFoundException;
import com.btg.domain.exception.FundNotSubscribedException;
import com.btg.domain.exception.InsufficientBalanceException;
import com.btg.domain.exception.MinimumAmountNotMetException;
import com.btg.domain.model.Client;
import com.btg.domain.model.Fund;
import com.btg.domain.model.Transaction;
import com.btg.domain.model.TransactionType;
import com.btg.domain.ports.in.ManageSubscriptionUseCase;
import com.btg.domain.ports.out.ClientRepositoryPort;
import com.btg.domain.ports.out.FundRepositoryPort;
import com.btg.domain.ports.out.NotificationPort;
import com.btg.domain.ports.out.TransactionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService implements ManageSubscriptionUseCase {

    private final ClientRepositoryPort clientRepositoryPort;
    private final FundRepositoryPort fundRepositoryPort;
    private final TransactionRepositoryPort transactionRepositoryPort;
    private final NotificationPort notificationPort;

    /** Procesa la lógica de negocio para abrir una nueva suscripción a un fondo */
    @Override
    public void subscribe(String clientId, String fundId, BigDecimal amount) {
        Client client = clientRepositoryPort.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Cliente no encontrado con ID: " + clientId));

        Fund fund = fundRepositoryPort.findById(fundId)
                .orElseThrow(() -> new FundNotFoundException("Fondo no encontrado con ID: " + fundId));

        if (client.getSubscribedFunds().contains(fundId)) {
            throw new FundAlreadySubscribedException("El cliente ya está suscrito al fondo " + fund.getName());
        }

        if (amount.compareTo(fund.getMinimumAmount()) < 0) {
            throw new MinimumAmountNotMetException("El monto mínimo para el fondo " + fund.getName() + " es " + fund.getMinimumAmount());
        }

        if (client.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException(fund.getName());
        }

        client.setBalance(client.getBalance().subtract(amount));
        client.getSubscribedFunds().add(fundId);
        clientRepositoryPort.save(client);

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .clientId(clientId)
                .fundId(fundId)
                .fundName(fund.getName())
                .type(TransactionType.OPENING)
                .amount(amount)
                .date(LocalDateTime.now())
                .build();
        
        transactionRepositoryPort.save(transaction);

        String message = String.format("Te has suscrito exitosamente al fondo %s con un monto de %s.", fund.getName(), amount);
        notificationPort.sendNotification(client, message);
    }

    /** Procesa la lógica de negocio para cancelar una suscripción a un fondo y retornar el saldo */
    @Override
    public void cancelSubscription(String clientId, String fundId) {
        Client client = clientRepositoryPort.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException("Cliente no encontrado con ID: " + clientId));

        Fund fund = fundRepositoryPort.findById(fundId)
                .orElseThrow(() -> new FundNotFoundException("Fondo no encontrado con ID: " + fundId));

        if (!client.getSubscribedFunds().contains(fundId)) {
            throw new FundNotSubscribedException("El cliente no está suscrito al fondo " + fund.getName());
        }

        BigDecimal amountToReturn = transactionRepositoryPort.findByClientId(clientId).stream()
                .filter(t -> t.getFundId().equals(fundId) && t.getType() == TransactionType.OPENING)
                .map(Transaction::getAmount)
                .reduce((first, second) -> second)
                .orElse(fund.getMinimumAmount());

        client.setBalance(client.getBalance().add(amountToReturn));
        client.getSubscribedFunds().remove(fundId);
        clientRepositoryPort.save(client);

        Transaction transaction = Transaction.builder()
                .id(UUID.randomUUID().toString())
                .clientId(clientId)
                .fundId(fundId)
                .fundName(fund.getName())
                .type(TransactionType.CANCELLATION)
                .amount(amountToReturn)
                .date(LocalDateTime.now())
                .build();
        
        transactionRepositoryPort.save(transaction);

        String message = String.format("Has cancelado tu suscripción al fondo %s. Se han retornado %s a tu saldo.", fund.getName(), amountToReturn);
        notificationPort.sendNotification(client, message);
    }
}
