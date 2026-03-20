package com.jewellery.dto;

import java.math.BigDecimal;

public class ProductStockDTO {

    private String productId;
    private String productName;
    private String productCode;
    private String category;
    private double weight;
    private double purity;
    private double price;
    private long totalQty;
    private long ownedQty;
    private long soldQty;
    private long onApprovalQty;
    private BigDecimal totalStockValue;
    private BigDecimal totalPurchaseValue;

    public ProductStockDTO() {
    }

    public ProductStockDTO(String productId, String productName, String productCode,
            String category, double weight, double purity, double price,
            long totalQty, long ownedQty, long soldQty, long onApprovalQty,
            BigDecimal totalStockValue, BigDecimal totalPurchaseValue) {
        this.productId = productId;
        this.productName = productName;
        this.productCode = productCode;
        this.category = category;
        this.weight = weight;
        this.purity = purity;
        this.price = price;
        this.totalQty = totalQty;
        this.ownedQty = ownedQty;
        this.soldQty = soldQty;
        this.onApprovalQty = onApprovalQty;
        this.totalStockValue = totalStockValue;
        this.totalPurchaseValue = totalPurchaseValue;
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

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public long getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(long totalQty) {
        this.totalQty = totalQty;
    }

    public long getOwnedQty() {
        return ownedQty;
    }

    public void setOwnedQty(long ownedQty) {
        this.ownedQty = ownedQty;
    }

    public long getSoldQty() {
        return soldQty;
    }

    public void setSoldQty(long soldQty) {
        this.soldQty = soldQty;
    }

    public long getOnApprovalQty() {
        return onApprovalQty;
    }

    public void setOnApprovalQty(long onApprovalQty) {
        this.onApprovalQty = onApprovalQty;
    }

    public BigDecimal getTotalStockValue() {
        return totalStockValue;
    }

    public void setTotalStockValue(BigDecimal totalStockValue) {
        this.totalStockValue = totalStockValue;
    }

    public BigDecimal getTotalPurchaseValue() {
        return totalPurchaseValue;
    }

    public void setTotalPurchaseValue(BigDecimal totalPurchaseValue) {
        this.totalPurchaseValue = totalPurchaseValue;
    }
}
