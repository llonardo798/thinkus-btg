package com.btg.infrastructure.adapters.in.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SubscriptionRequest {
    @NotBlank(message = "El ID del cliente no puede estar vacío")
    private String clientId;

    @NotBlank(message = "El ID del fondo no puede estar vacío")
    private String fundId;

    @NotNull(message = "El monto no puede ser nulo")
    @DecimalMin(value = "0.0", inclusive = false, message = "El monto debe ser mayor a cero")
    private BigDecimal amount;
}
