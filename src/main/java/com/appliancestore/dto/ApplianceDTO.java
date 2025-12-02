package com.appliancestore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceDTO {
    private Long id;
    
    @NotBlank(message = "{validation.appliance.name.notblank}")
    private String name;
    
    private String description;
    
    @NotNull(message = "{validation.appliance.price.notnull}")
    @DecimalMin(value = "0.01", message = "{validation.appliance.price.min}")
    private BigDecimal price;
    
    @NotNull(message = "{validation.appliance.stock.notnull}")
    @Min(value = 0, message = "{validation.appliance.stock.min}")
    private Integer stockQuantity;
    
    @NotNull(message = "{validation.appliance.category.notnull}")
    private Long categoryId;
    
    private String categoryName;
}


