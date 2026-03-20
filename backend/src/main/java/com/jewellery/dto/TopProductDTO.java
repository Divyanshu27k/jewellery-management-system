package com.jewellery.dto;

public class TopProductDTO {

    private String productName;
    private long quantitySold;

    public TopProductDTO(String productName, long quantitySold) {
        this.productName = productName;
        this.quantitySold = quantitySold;
    }

    public String getProductName() {
        return productName;
    }

    public long getQuantitySold() {
        return quantitySold;
    }
}
