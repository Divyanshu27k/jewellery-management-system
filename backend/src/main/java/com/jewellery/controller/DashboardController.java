package com.jewellery.controller;

import com.jewellery.dto.*;
import com.jewellery.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/summary")
    public DashboardSummaryDTO getSummary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/sales/monthly")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<MonthlySalesDTO> getMonthlySales() {
        return dashboardService.getMonthlySales();
    }

    @GetMapping("/top-products")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<TopProductDTO> getTopSellingProducts() {
        return dashboardService.getTopSellingProducts();
    }

    @GetMapping("/inventory-value")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public BigDecimal getInventoryValue() {
        return dashboardService.getTotalInventoryValue();
    }

    @GetMapping("/inventory/low-stock/count")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public long getLowStockCount() {
        return dashboardService.getLowStockCount();
    }

    @GetMapping("/inventory-category-value")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<InventoryCategoryValueDTO> getInventoryCategoryValue() {
        return dashboardService.getInventoryValueByCategory();
    }

    @GetMapping("/monthly-profit")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<MonthlyProfitDTO> getMonthlyProfit() {
        return dashboardService.getMonthlyProfit();
    }

    @GetMapping("/vendor-purchases")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<VendorPurchaseDTO> getVendorPurchaseDistribution() {
        return dashboardService.getVendorPurchaseDistribution();
    }

    @GetMapping("/top-customers")
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    public List<TopCustomerDTO> getTopCustomers() {
        return dashboardService.getTopCustomers();
    }
}
