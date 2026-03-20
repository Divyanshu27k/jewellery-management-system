package com.jewellery.model;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Document(collection = "gold_rates")
public class GoldRate {

    private String id;

    private LocalDate date; // date of rate
    private BigDecimal rate24K; // other carats are derived from this

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getRate24K() {
        return rate24K;
    }

    public void setRate24K(BigDecimal rate24K) {
        this.rate24K = rate24K;
    }
}
