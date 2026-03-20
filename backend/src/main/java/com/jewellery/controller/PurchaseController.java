package com.jewellery.controller;

import com.jewellery.model.Purchase;
import com.jewellery.service.PurchaseService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/jangad")
    public Purchase createJangad(@RequestBody Purchase purchase) {
        return purchaseService.createJangadPurchase(purchase);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/direct")
    public Purchase createDirect(@RequestBody Purchase purchase) {
        return purchaseService.createDirectPurchase(purchase);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/convert/{id}")
    public Purchase convert(@PathVariable("id") String id) {
        return purchaseService.convertJangadToFinalPurchase(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public List<Purchase> getAllPurchases() {
        return purchaseService.getAllPurchases();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/jangad/overdue")
    public List<Purchase> getOverdueJangadPurchases() {
        return purchaseService.getOverdueJangadPurchases();
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/{id}")
    public Purchase getPurchaseById(@PathVariable("id") String id) {
        return purchaseService.getPurchaseById(id);
    }

}
