package com.appliancestore.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {
    private Long id;
    
    @NotNull(message = "{validation.orderitem.appliance.notnull}")
    private Long applianceId;
    
    private String applianceName;
    
    @NotNull(message = "{validation.orderitem.quantity.notnull}")
    @Min(value = 1, message = "{validation.orderitem.quantity.min}")
    private Integer quantity;
    
    private BigDecimal price;
    private BigDecimal subtotal;
}


