package com.jewellery.repository;

import com.jewellery.model.Bill;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BillRepository extends MongoRepository<Bill, String> {
    List<Bill> findByCustomerId(String customerId);

    List<Bill> findByBillDateBetween(LocalDateTime from, LocalDateTime to);

    // Count bills whose invoiceNumber starts with a prefix (for sequential
    // numbering)
    long countByInvoiceNumberStartingWith(String prefix);
}
