package com.btg.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.dizitart.no2.objects.Id;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    @Id
    private String id;
    private String name;
    private BigDecimal balance;
    private NotificationType notificationPreference;
    
    @Builder.Default
    private List<String> subscribedFunds = new ArrayList<>(); // Almacena IDs de fondos suscritos
}
