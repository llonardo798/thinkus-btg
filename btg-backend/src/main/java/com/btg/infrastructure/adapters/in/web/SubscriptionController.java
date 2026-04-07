package com.btg.infrastructure.adapters.in.web;

import com.btg.domain.ports.in.ManageSubscriptionUseCase;
import com.btg.infrastructure.adapters.in.web.dto.SubscriptionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final ManageSubscriptionUseCase manageSubscriptionUseCase;

    /** Abre una nueva suscripción a un fondo para un cliente */
    @PostMapping("/open")
    public ResponseEntity<String> subscribe(@Valid @RequestBody SubscriptionRequest request) {
        manageSubscriptionUseCase.subscribe(request.getClientId(), request.getFundId(), request.getAmount());
        return ResponseEntity.ok("Suscripción exitosa al fondo");
    }

    /** Cancela una suscripción activa de un cliente a un fondo */
    @PostMapping("/cancel")
    public ResponseEntity<String> cancelSubscription(@RequestParam String clientId, @RequestParam String fundId) {
        manageSubscriptionUseCase.cancelSubscription(clientId, fundId);
        return ResponseEntity.ok("Suscripción cancelada exitosamente");
    }
}
