package com.jewellery.service;

import com.jewellery.model.Inventory;
import com.jewellery.model.Purchase;
import com.jewellery.model.PurchaseStatus;
import com.jewellery.model.Vendor;
import com.jewellery.repository.InventoryRepository;
import com.jewellery.repository.PurchaseRepository;
import com.jewellery.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;
    private final PurchaseRepository purchaseRepository;
    private final InventoryRepository inventoryRepository;

    public VendorService(VendorRepository vendorRepository,
            PurchaseRepository purchaseRepository,
            InventoryRepository inventoryRepository) {
        this.vendorRepository = vendorRepository;
        this.purchaseRepository = purchaseRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // Create or Update Vendor with validation
    public Vendor saveVendor(Vendor vendor) {
        // Validate required fields
        if (vendor.getVendorName() == null || vendor.getVendorName().trim().isEmpty()) {
            throw new RuntimeException("Vendor name is required");
        }
        if (vendor.getPhone() == null || vendor.getPhone().trim().isEmpty()) {
            throw new RuntimeException("Phone number is required");
        }
        // Validate phone format (10 digits)
        String phone = vendor.getPhone().replaceAll("[\\s\\-]", "");
        if (!phone.matches("\\d{10}")) {
            throw new RuntimeException("Phone number must be 10 digits");
        }
        // Validate GST number format if provided
        if (vendor.getGstNumber() != null && !vendor.getGstNumber().trim().isEmpty()) {
            String gst = vendor.getGstNumber().trim();
            if (gst.length() != 15) {
                throw new RuntimeException("GST number must be 15 characters");
            }
        }

        return vendorRepository.save(vendor);
    }

    // Get all active vendors
    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    // Get vendor by ID
    public Optional<Vendor> getVendorById(String id) {
        return vendorRepository.findById(id);
    }

    // Deactivate vendor with validation
    public void deactivateVendor(String id) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));

        // Check for active purchases (ON_APPROVAL status)
        List<Purchase> activePurchases = purchaseRepository.findByVendorId(id);
        long onApprovalCount = activePurchases.stream()
                .filter(p -> p.getStatus() == PurchaseStatus.ON_APPROVAL)
                .count();
        if (onApprovalCount > 0) {
            throw new RuntimeException("Cannot delete vendor '" + vendor.getVendorName()
                    + "' — " + onApprovalCount + " purchase(s) are still on approval");
        }

        // Check for owned inventory linked to this vendor
        List<Inventory> vendorInventory = inventoryRepository.findByVendorId(id);
        long ownedCount = vendorInventory.stream()
                .filter(inv -> inv.getStatus() == Inventory.InventoryStatus.OWNED)
                .count();
        if (ownedCount > 0) {
            throw new RuntimeException("Cannot delete vendor '" + vendor.getVendorName()
                    + "' — " + ownedCount + " inventory item(s) are still in stock from this vendor");
        }

        vendorRepository.deleteById(id);
    }
}
