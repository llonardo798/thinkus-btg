package com.btg.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.dizitart.no2.objects.Id;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fund {
    @Id
    private String id;
    private String name;
    private BigDecimal minimumAmount;
    private String category;
}
