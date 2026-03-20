package com.jewellery.controller;

import com.jewellery.model.Vendor;
import com.jewellery.service.VendorService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {
    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    // Create Vendor
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Vendor> createVendor(@RequestBody Vendor vendor) {
        return ResponseEntity.ok(vendorService.saveVendor(vendor));
    }

    // Update Vendor
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Vendor> updateVendor(@PathVariable("id") String id, @RequestBody Vendor vendor) {
        return vendorService.getVendorById(id)
                .map(existing -> {
                    existing.setVendorName(vendor.getVendorName());
                    existing.setPhone(vendor.getPhone());
                    existing.setAddress(vendor.getAddress());
                    existing.setGstNumber(vendor.getGstNumber());
                    existing.setEmail(vendor.getEmail());
                    return ResponseEntity.ok(vendorService.saveVendor(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Get All Vendors
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public ResponseEntity<List<Vendor>> getAllVendors() {
        return ResponseEntity.ok(vendorService.getAllVendors());
    }

    // Get Vendor by ID
    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/{id}")
    public ResponseEntity<Vendor> getVendorById(@PathVariable("id") String id) {
        return vendorService.getVendorById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Deactivate Vendor
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deactivateVendor(@PathVariable("id") String id) {
        vendorService.deactivateVendor(id);
        return ResponseEntity.ok("Vendor deactivated successfully");
    }
}
