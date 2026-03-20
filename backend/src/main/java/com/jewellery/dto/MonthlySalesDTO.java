package com.jewellery.dto;

import java.math.BigDecimal;

public class MonthlySalesDTO {

    private String month;
    private BigDecimal sales;

    public MonthlySalesDTO(String month, BigDecimal sales) {
        this.month = month;
        this.sales = sales;
    }

    public String getMonth() {
        return month;
    }

    public BigDecimal getSales() {
        return sales;
    }
}
