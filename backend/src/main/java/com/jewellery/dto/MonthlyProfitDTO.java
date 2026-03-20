package com.jewellery.dto;

import java.math.BigDecimal;

public class MonthlyProfitDTO {

    private String month;
    private BigDecimal profit;

    public MonthlyProfitDTO(String month, BigDecimal profit) {
        this.month = month;
        this.profit = profit;
    }

    public String getMonth() {
        return month;
    }

    public BigDecimal getProfit() {
        return profit;
    }
}
