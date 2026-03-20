package com.jewellery.controller;

import com.jewellery.dto.InventorySummaryDTO;
import com.jewellery.dto.ProductStockDTO;
import com.jewellery.model.Inventory;
import com.jewellery.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Inventory> addInventory(@RequestBody Map<String, Object> request) {

        String productId = (String) request.get("productId");
        BigDecimal purchaseValue = new BigDecimal(request.get("purchaseValue").toString());
        String vendorId = (String) request.get("vendorId");

        Inventory inventory = inventoryService.addInventory(
                productId,
                purchaseValue,
                vendorId);

        return ResponseEntity.ok(inventory);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Inventory>> getInventoryByProduct(
            @PathVariable("productId") String productId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByProduct(productId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/summary")
    public ResponseEntity<InventorySummaryDTO> getInventorySummary(
            org.springframework.security.core.Authentication authentication) {
        InventorySummaryDTO summary = inventoryService.getInventorySummary();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            summary.setTotalPurchaseValue(BigDecimal.ZERO);
            summary.setTotalSoldValue(BigDecimal.ZERO);
        }

        return ResponseEntity.ok(summary);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/product-stock")
    public ResponseEntity<List<ProductStockDTO>> getProductWiseStock(
            org.springframework.security.core.Authentication authentication) {
        List<ProductStockDTO> stocks = inventoryService.getProductWiseStock();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            stocks.forEach(s -> {
                s.setPrice(0);
                s.setTotalStockValue(BigDecimal.ZERO);
                s.setTotalPurchaseValue(BigDecimal.ZERO);
            });
        }
        return ResponseEntity.ok(stocks);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/low-stock")
    public ResponseEntity<List<com.jewellery.model.Product>> getLowStock(
            @RequestParam(defaultValue = "5") int threshold) {
        return ResponseEntity.ok(inventoryService.getLowStockProducts(threshold));
    }
}
