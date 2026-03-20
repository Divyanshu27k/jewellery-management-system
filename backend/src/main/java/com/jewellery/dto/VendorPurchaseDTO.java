package com.jewellery.dto;

import java.math.BigDecimal;

public class VendorPurchaseDTO {

    private String vendorName;
    private BigDecimal totalPurchase;

    public VendorPurchaseDTO(String vendorName, BigDecimal totalPurchase) {
        this.vendorName = vendorName;
        this.totalPurchase = totalPurchase;
    }

    public String getVendorName() {
        return vendorName;
    }

    public BigDecimal getTotalPurchase() {
        return totalPurchase;
    }
}
