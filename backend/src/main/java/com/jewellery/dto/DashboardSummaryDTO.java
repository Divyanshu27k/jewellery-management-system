package com.jewellery.dto;

import java.math.BigDecimal;

public class DashboardSummaryDTO {

    private BigDecimal totalSales;
    private BigDecimal totalPurchases;
    private BigDecimal estimatedProfit;
    private BigDecimal todayGoldRate;

    private long totalProducts;
    private long totalCustomers;
    private long pendingJangad;

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    public BigDecimal getTotalPurchases() {
        return totalPurchases;
    }

    public void setTotalPurchases(BigDecimal totalPurchases) {
        this.totalPurchases = totalPurchases;
    }

    public BigDecimal getEstimatedProfit() {
        return estimatedProfit;
    }

    public void setEstimatedProfit(BigDecimal estimatedProfit) {
        this.estimatedProfit = estimatedProfit;
    }

    public BigDecimal getTodayGoldRate() {
        return todayGoldRate;
    }

    public void setTodayGoldRate(BigDecimal todayGoldRate) {
        this.todayGoldRate = todayGoldRate;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public void setTotalProducts(long totalProducts) {
        this.totalProducts = totalProducts;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getPendingJangad() {
        return pendingJangad;
    }

    public void setPendingJangad(long pendingJangad) {
        this.pendingJangad = pendingJangad;
    }
}
