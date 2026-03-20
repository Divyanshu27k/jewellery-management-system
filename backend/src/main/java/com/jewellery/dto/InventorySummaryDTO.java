package com.jewellery.dto;

import java.math.BigDecimal;

public class InventorySummaryDTO {

    private long totalItems;
    private long ownedCount;
    private long soldCount;
    private long onApprovalCount;
    private BigDecimal totalPurchaseValue;
    private BigDecimal totalSoldValue;

    public InventorySummaryDTO() {
    }

    public InventorySummaryDTO(long totalItems, long ownedCount, long soldCount,
            long onApprovalCount, BigDecimal totalPurchaseValue,
            BigDecimal totalSoldValue) {
        this.totalItems = totalItems;
        this.ownedCount = ownedCount;
        this.soldCount = soldCount;
        this.onApprovalCount = onApprovalCount;
        this.totalPurchaseValue = totalPurchaseValue;
        this.totalSoldValue = totalSoldValue;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(long totalItems) {
        this.totalItems = totalItems;
    }

    public long getOwnedCount() {
        return ownedCount;
    }

    public void setOwnedCount(long ownedCount) {
        this.ownedCount = ownedCount;
    }

    public long getSoldCount() {
        return soldCount;
    }

    public void setSoldCount(long soldCount) {
        this.soldCount = soldCount;
    }

    public long getOnApprovalCount() {
        return onApprovalCount;
    }

    public void setOnApprovalCount(long onApprovalCount) {
        this.onApprovalCount = onApprovalCount;
    }

    public BigDecimal getTotalPurchaseValue() {
        return totalPurchaseValue;
    }

    public void setTotalPurchaseValue(BigDecimal totalPurchaseValue) {
        this.totalPurchaseValue = totalPurchaseValue;
    }

    public BigDecimal getTotalSoldValue() {
        return totalSoldValue;
    }

    public void setTotalSoldValue(BigDecimal totalSoldValue) {
        this.totalSoldValue = totalSoldValue;
    }
}
