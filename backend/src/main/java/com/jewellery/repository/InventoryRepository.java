package com.jewellery.repository;

import com.jewellery.model.Inventory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryRepository extends MongoRepository<Inventory, String> {

    List<Inventory> findByProductId(String productId);

    List<Inventory> findByApprovalReference(String approvalReference);

    void deleteByApprovalReference(String approvalReference);

    List<Inventory> findByStatus(Inventory.InventoryStatus status);

    long countByStatus(Inventory.InventoryStatus status);

    List<Inventory> findByVendorId(String vendorId);
}
