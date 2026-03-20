package com.jewellery.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO for creating a new bill. Accepts per-item wastage/discount
 * and optional invoice-level discount.
 */
public class CreateBillRequest {

    private String customerId;
    private List<BillItemRequest> items;
    private BigDecimal invoiceDiscount; // overall discount, optional

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<BillItemRequest> getItems() {
        return items;
    }

    public void setItems(List<BillItemRequest> items) {
        this.items = items;
    }

    public BigDecimal getInvoiceDiscount() {
        return invoiceDiscount;
    }

    public void setInvoiceDiscount(BigDecimal invoiceDiscount) {
        this.invoiceDiscount = invoiceDiscount;
    }

    /**
     * Per-item request with optional wastage and discount.
     */
    public static class BillItemRequest {
        private String inventoryId;
        private double wastagePercent; // default 0
        private BigDecimal discount; // default 0

        public String getInventoryId() {
            return inventoryId;
        }

        public void setInventoryId(String inventoryId) {
            this.inventoryId = inventoryId;
        }

        public double getWastagePercent() {
            return wastagePercent;
        }

        public void setWastagePercent(double wastagePercent) {
            this.wastagePercent = wastagePercent;
        }

        public BigDecimal getDiscount() {
            return discount;
        }

        public void setDiscount(BigDecimal discount) {
            this.discount = discount;
        }
    }
}
