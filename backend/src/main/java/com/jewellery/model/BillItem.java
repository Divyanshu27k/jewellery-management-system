package com.jewellery.model;

import java.math.BigDecimal;

/**
 * Embedded sub-document representing a single item in a Bill.
 * Stores complete pricing breakdown for traceability.
 */
public class BillItem {

    private String inventoryId;
    private String productId;
    private String productName;
    private String productCode;
    private String category;

    // Weight & purity
    private double weight; // 3 decimal precision
    private double purity; // e.g. 22, 18, 24

    // Rate & value
    private BigDecimal goldRateUsed; // purity-derived rate per 10g
    private BigDecimal goldValue; // weight × goldRateUsed / 10

    // Charges
    private BigDecimal makingCharges;

    // Wastage
    private double wastagePercent; // e.g. 2.5
    private BigDecimal wastageValue; // goldValue × wastagePercent / 100

    // Discount
    private BigDecimal itemDiscount; // per-item discount amount

    // Final
    private BigDecimal itemTotal; // goldValue + making + wastage - discount

    private BigDecimal purchasePrice; // Purchase cost from inventory

    // Getters and Setters
    public String getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(String inventoryId) {
        this.inventoryId = inventoryId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getPurity() {
        return purity;
    }

    public void setPurity(double purity) {
        this.purity = purity;
    }

    public BigDecimal getGoldRateUsed() {
        return goldRateUsed;
    }

    public void setGoldRateUsed(BigDecimal goldRateUsed) {
        this.goldRateUsed = goldRateUsed;
    }

    public BigDecimal getGoldValue() {
        return goldValue;
    }

    public void setGoldValue(BigDecimal goldValue) {
        this.goldValue = goldValue;
    }

    public BigDecimal getMakingCharges() {
        return makingCharges;
    }

    public void setMakingCharges(BigDecimal makingCharges) {
        this.makingCharges = makingCharges;
    }

    public double getWastagePercent() {
        return wastagePercent;
    }

    public void setWastagePercent(double wastagePercent) {
        this.wastagePercent = wastagePercent;
    }

    public BigDecimal getWastageValue() {
        return wastageValue;
    }

    public void setWastageValue(BigDecimal wastageValue) {
        this.wastageValue = wastageValue;
    }

    public BigDecimal getItemDiscount() {
        return itemDiscount;
    }

    public void setItemDiscount(BigDecimal itemDiscount) {
        this.itemDiscount = itemDiscount;
    }

    public BigDecimal getItemTotal() {
        return itemTotal;
    }

    public void setItemTotal(BigDecimal itemTotal) {
        this.itemTotal = itemTotal;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }
}
