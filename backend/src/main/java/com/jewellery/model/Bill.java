package com.jewellery.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "bills")
public class Bill {

    @Id
    private String id;

    // Structured invoice number: INV-YYYYMMDD-XXXX
    private String invoiceNumber;

    // Customer who bought the jewellery
    private String customerId;

    // Detailed item breakdown
    private List<BillItem> items;

    // Inventory IDs (kept for backward compat & quick lookup)
    private List<String> inventoryIds;

    // Billing values
    private BigDecimal goldRate; // 24K rate used at time of billing
    private BigDecimal subtotal; // sum of all item totals
    private BigDecimal wastageTotal; // sum of all wastage values
    private BigDecimal discountTotal; // sum of all item discounts
    private BigDecimal invoiceDiscount; // overall invoice-level discount
    private BigDecimal taxableAmount; // subtotal - invoiceDiscount
    private BigDecimal cgstAmount; // 1.5%
    private BigDecimal sgstAmount; // 1.5%
    private BigDecimal gstAmount; // cgst + sgst (3% total)
    private BigDecimal totalAmount; // taxableAmount + gst

    private LocalDateTime billDate = LocalDateTime.now();

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public List<BillItem> getItems() {
        return items;
    }

    public void setItems(List<BillItem> items) {
        this.items = items;
    }

    public List<String> getInventoryIds() {
        return inventoryIds;
    }

    public void setInventoryIds(List<String> inventoryIds) {
        this.inventoryIds = inventoryIds;
    }

    public BigDecimal getGoldRate() {
        return goldRate;
    }

    public void setGoldRate(BigDecimal goldRate) {
        this.goldRate = goldRate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getWastageTotal() {
        return wastageTotal;
    }

    public void setWastageTotal(BigDecimal wastageTotal) {
        this.wastageTotal = wastageTotal;
    }

    public BigDecimal getDiscountTotal() {
        return discountTotal;
    }

    public void setDiscountTotal(BigDecimal discountTotal) {
        this.discountTotal = discountTotal;
    }

    public BigDecimal getInvoiceDiscount() {
        return invoiceDiscount;
    }

    public void setInvoiceDiscount(BigDecimal invoiceDiscount) {
        this.invoiceDiscount = invoiceDiscount;
    }

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public BigDecimal getCgstAmount() {
        return cgstAmount;
    }

    public void setCgstAmount(BigDecimal cgstAmount) {
        this.cgstAmount = cgstAmount;
    }

    public BigDecimal getSgstAmount() {
        return sgstAmount;
    }

    public void setSgstAmount(BigDecimal sgstAmount) {
        this.sgstAmount = sgstAmount;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDateTime billDate) {
        this.billDate = billDate;
    }
}
