package com.jewellery.repository;

import com.jewellery.model.Purchase;
import com.jewellery.model.PurchaseStatus;
import com.jewellery.model.PurchaseType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PurchaseRepository extends MongoRepository<Purchase, String> {

    // get all
    List<Purchase> findByPurchaseType(PurchaseType purchaseType);

    // get by status
    List<Purchase> findByStatus(PurchaseStatus status);

    // get active jangad purchase
    List<Purchase> findByPurchaseTypeAndStatus(
            PurchaseType purchaseType,
            PurchaseStatus purchaseStatus);

    List<Purchase> findByVendorId(String vendorId);

    List<Purchase> findByPurchaseTypeAndStatusAndValidUntilBefore(
            PurchaseType purchaseType,
            PurchaseStatus purchaseStatus,
            java.time.LocalDate validUntil);

    List<Purchase> findByPurchaseDateBetween(java.time.LocalDateTime from, java.time.LocalDateTime to);
}
