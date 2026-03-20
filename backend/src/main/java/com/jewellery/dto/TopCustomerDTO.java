package com.jewellery.dto;

import java.math.BigDecimal;

public class TopCustomerDTO {

    private String customerName;
    private BigDecimal totalSpent;

    public TopCustomerDTO(String customerName, BigDecimal totalSpent) {
        this.customerName = customerName;
        this.totalSpent = totalSpent;
    }

    public String getCustomerName() {
        return customerName;
    }

    public BigDecimal getTotalSpent() {
        return totalSpent;
    }
}
