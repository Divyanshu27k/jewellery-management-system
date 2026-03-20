package com.jewellery.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Document(collection = "purchases")
public class Purchase {

    @Id
    private String id;

    // DIRECT or JANGAD
    private PurchaseType purchaseType;

    // Invoice No (Direct) OR Jangad No (Approval)
    private String referenceNumber;

    private LocalDate purchaseDate;

    // for Jangad
    private LocalDate validUntil;

    // Products included in this purchase
    private List<String> productIds;

    // Applied during conversion / direct purchase
    private BigDecimal goldRate;
    private BigDecimal makingCharge;
    private double wastagePercentage;

    // Final calculated value (only after conversion)
    private BigDecimal finalAmount;

    // Status of purchase
    private PurchaseStatus status;

    private double netGoldWeight;
    private String vendorId;

    // Wholesaler's original invoice number
    private String vendorInvoiceNumber;

    // Purchase notes/remarks
    private String notes;

    // --- Getters and Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public PurchaseType getPurchaseType() {
        return purchaseType;
    }

    public void setPurchaseType(PurchaseType purchaseType) {
        this.purchaseType = purchaseType;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getValidUntil() {
        return validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(List<String> productIds) {
        this.productIds = productIds;
    }

    public BigDecimal getGoldRate() {
        return goldRate;
    }

    public void setGoldRate(BigDecimal goldRate) {
        this.goldRate = goldRate;
    }

    public BigDecimal getMakingCharge() {
        return makingCharge;
    }

    public void setMakingCharge(BigDecimal makingCharge) {
        this.makingCharge = makingCharge;
    }

    public double getWastagePercentage() {
        return wastagePercentage;
    }

    public void setWastagePercentage(double wastagePercentage) {
        this.wastagePercentage = wastagePercentage;
    }

    public BigDecimal getFinalAmount() {
        return finalAmount;
    }

    public void setFinalAmount(BigDecimal finalAmount) {
        this.finalAmount = finalAmount;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public void setStatus(PurchaseStatus status) {
        this.status = status;
    }

    public double getNetGoldWeight() {
        return netGoldWeight;
    }

    public void setNetGoldWeight(double netGoldWeight) {
        this.netGoldWeight = netGoldWeight;
    }

    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getVendorInvoiceNumber() {
        return vendorInvoiceNumber;
    }

    public void setVendorInvoiceNumber(String vendorInvoiceNumber) {
        this.vendorInvoiceNumber = vendorInvoiceNumber;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
