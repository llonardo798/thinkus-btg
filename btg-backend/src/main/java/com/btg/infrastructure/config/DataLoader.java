package com.btg.infrastructure.config;

import com.btg.domain.model.Client;
import com.btg.domain.model.Fund;
import com.btg.domain.model.NotificationType;
import com.btg.domain.ports.out.ClientRepositoryPort;
import com.btg.domain.ports.out.FundRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final ClientRepositoryPort clientRepositoryPort;
    private final FundRepositoryPort fundRepositoryPort;

    /** Carga los datos iniciales de prueba para el sistema */
    @Override
    public void run(String... args) {
        log.info("Iniciando carga de datos de prueba...");

        List<Client> clientesIniciales = List.of(
            Client.builder()
                .id("1")
                .name("Carlos Pérez (Email)")
                .balance(new BigDecimal("500000.00"))
                .notificationPreference(NotificationType.EMAIL)
                .subscribedFunds(new ArrayList<>())
                .build(),
            Client.builder()
                .id("2")
                .name("María López (SMS)")
                .balance(new BigDecimal("800000.00"))
                .notificationPreference(NotificationType.SMS)
                .subscribedFunds(new ArrayList<>())
                .build(),
            Client.builder()
                .id("3")
                .name("Juan Gómez (Email)")
                .balance(new BigDecimal("1000000.00"))
                .notificationPreference(NotificationType.EMAIL)
                .subscribedFunds(new ArrayList<>())
                .build()
        );

        clientesIniciales.forEach(client -> {
            if (clientRepositoryPort.findById(client.getId()).isEmpty()) {
                clientRepositoryPort.save(client);
                log.info("Cliente cargado: {} [ID: {}] [Pref: {}]", 
                    client.getName(), client.getId(), client.getNotificationPreference());
            }
        });

        if (fundRepositoryPort.findAll().isEmpty()) {
            List<Fund> fondos = List.of(
                new Fund("1", "FPV_BTG_PACTUAL_RECAUDADORA", new BigDecimal("75000.00"), "FPV"),
                new Fund("2", "FPV_BTG_PACTUAL_ECOPETROL", new BigDecimal("125000.00"), "FPV"),
                new Fund("3", "DEUDAPRIVADA", new BigDecimal("50000.00"), "FIC"),
                new Fund("4", "FDO-ACCIONES", new BigDecimal("250000.00"), "FIC"),
                new Fund("5", "FPV_BTG_PACTUAL_DINAMICA", new BigDecimal("100000.00"), "FPV")
            );
            fondos.forEach(fundRepositoryPort::save);
            log.info("Fondos iniciales cargados con éxito.");
        }
    }
}
