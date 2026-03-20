package com.jewellery.service;

import com.jewellery.dto.InventorySummaryDTO;
import com.jewellery.dto.ProductStockDTO;
import com.jewellery.model.Inventory;
import com.jewellery.model.Product;
import com.jewellery.repository.InventoryRepository;
import com.jewellery.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public InventoryService(InventoryRepository inventoryRepository,
            ProductRepository productRepository) {
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    // ✅ Add single jewellery piece (Stock IN)
    public Inventory addInventory(String productId,
            BigDecimal purchaseValue,
            String vendorId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Increase product stock
        product.setStockQty(product.getStockQty() + 1);
        productRepository.save(product);

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setPurchaseValue(purchaseValue);
        inventory.setVendorId(vendorId);
        inventory.setStatus(Inventory.InventoryStatus.OWNED);

        return inventoryRepository.save(inventory);
    }

    // ✅ Get all inventory
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // ✅ Get inventory by product
    public List<Inventory> getInventoryByProduct(String productId) {
        return inventoryRepository.findByProductId(productId);
    }

    // ✅ Mark inventory as SOLD (used by BillingService)
    public void markAsSold(String inventoryId) {

        Inventory inventory = inventoryRepository.findById(inventoryId)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        if (inventory.getStatus() != Inventory.InventoryStatus.OWNED) {
            throw new RuntimeException("Inventory not available for sale");
        }

        Product product = productRepository.findById(inventory.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (product.getStockQty() <= 0) {
            throw new RuntimeException("Insufficient stock");
        }

        // Reduce stock
        product.setStockQty(product.getStockQty() - 1);
        productRepository.save(product);

        // Update status
        inventory.setStatus(Inventory.InventoryStatus.SOLD);
        inventoryRepository.save(inventory);
    }

    // ✅ Get Low Stock Products
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findByStockQtyLessThan(threshold);
    }

    // ✅ Get Inventory Summary (counts + values by status)
    public InventorySummaryDTO getInventorySummary() {
        long totalItems = inventoryRepository.count();
        long ownedCount = inventoryRepository.countByStatus(Inventory.InventoryStatus.OWNED);
        long soldCount = inventoryRepository.countByStatus(Inventory.InventoryStatus.SOLD);
        long onApprovalCount = inventoryRepository.countByStatus(Inventory.InventoryStatus.ON_APPROVAL);

        // Calculate total purchase value (OWNED items)
        List<Inventory> ownedItems = inventoryRepository.findByStatus(Inventory.InventoryStatus.OWNED);
        BigDecimal totalPurchaseValue = ownedItems.stream()
                .map(Inventory::getPurchaseValue)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate total sold value (SOLD items)
        List<Inventory> soldItems = inventoryRepository.findByStatus(Inventory.InventoryStatus.SOLD);
        BigDecimal totalSoldValue = soldItems.stream()
                .map(Inventory::getPurchaseValue)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new InventorySummaryDTO(totalItems, ownedCount, soldCount,
                onApprovalCount, totalPurchaseValue, totalSoldValue);
    }

    // ✅ Get Product-Wise Stock (grouped by product)
    public List<ProductStockDTO> getProductWiseStock() {
        List<Inventory> allInventory = inventoryRepository.findAll();
        Map<String, List<Inventory>> grouped = allInventory.stream()
                .collect(Collectors.groupingBy(Inventory::getProductId));

        List<ProductStockDTO> result = new ArrayList<>();

        for (Map.Entry<String, List<Inventory>> entry : grouped.entrySet()) {
            String productId = entry.getKey();
            List<Inventory> items = entry.getValue();

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null)
                continue;

            long ownedQty = items.stream()
                    .filter(i -> i.getStatus() == Inventory.InventoryStatus.OWNED).count();
            long soldQty = items.stream()
                    .filter(i -> i.getStatus() == Inventory.InventoryStatus.SOLD).count();
            long onApprovalQty = items.stream()
                    .filter(i -> i.getStatus() == Inventory.InventoryStatus.ON_APPROVAL).count();

            BigDecimal stockValue = items.stream()
                    .filter(i -> i.getStatus() == Inventory.InventoryStatus.OWNED)
                    .map(Inventory::getPurchaseValue)
                    .filter(v -> v != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // Total purchase value (ALL items, regardless of status)
            BigDecimal totalPurchaseValue = items.stream()
                    .map(Inventory::getPurchaseValue)
                    .filter(v -> v != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(new ProductStockDTO(
                    productId,
                    product.getProductName(),
                    product.getProductCode(),
                    product.getCategory(),
                    product.getWeight(),
                    product.getPurity(),
                    product.getPrice(),
                    items.size(),
                    ownedQty,
                    soldQty,
                    onApprovalQty,
                    stockValue,
                    totalPurchaseValue));
        }

        // Sort: products with stock first, then by ownedQty descending
        result.sort((a, b) -> Long.compare(b.getOwnedQty(), a.getOwnedQty()));
        return result;
    }
}
