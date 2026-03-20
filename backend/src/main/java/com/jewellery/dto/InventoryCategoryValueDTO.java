package com.jewellery.dto;

import java.math.BigDecimal;

public class InventoryCategoryValueDTO {

    private String category;
    private BigDecimal value;

    public InventoryCategoryValueDTO(String category, BigDecimal value) {
        this.category = category;
        this.value = value;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getValue() {
        return value;
    }
}
