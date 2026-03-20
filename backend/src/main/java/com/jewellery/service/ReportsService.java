package com.jewellery.service;

import com.jewellery.model.*;
import com.jewellery.repository.BillRepository;
import com.jewellery.repository.PurchaseRepository;
import com.jewellery.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

@Service
public class ReportsService {

    private final BillRepository billRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;

    public ReportsService(BillRepository billRepository,
            PurchaseRepository purchaseRepository,
            ProductRepository productRepository) {
        this.billRepository = billRepository;
        this.purchaseRepository = purchaseRepository;
        this.productRepository = productRepository;
    }

    // 1️⃣ SALES SUMMARY (DASHBOARD)
    public Map<String, Object> salesSummary(boolean isAdmin) {

        List<Bill> bills;
        if (isAdmin) {
            bills = billRepository.findAll();
        } else {
            // For Staff: Only today's sales summary
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
            bills = billRepository.findByBillDateBetween(todayStart, todayEnd);
        }

        BigDecimal totalSales = bills.stream()
                .map(bill -> bill.getTotalAmount() != null ? bill.getTotalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalSales", totalSales);
        summary.put("totalBills", bills.size());
        summary.put("isTodayOnly", !isAdmin);

        return summary;
    }

    // 2️⃣ ALL SALES
    public List<Bill> allSales() {
        return billRepository.findAll();
    }

    // 3️⃣ CUSTOMER-WISE SALES
    public List<Bill> salesByCustomer(String customerId) {
        return billRepository.findByCustomerId(customerId);
    }

    // 4️⃣ VENDOR-WISE PURCHASES
    public List<Purchase> purchasesByVendor(String vendorId) {
        return purchaseRepository.findByVendorId(vendorId);
    }

    // 5️⃣ PENDING JANGAD (USING PURCHASE REPO)
    public List<Purchase> pendingJangad() {
        return purchaseRepository.findByPurchaseTypeAndStatus(
                PurchaseType.JANGAD,
                PurchaseStatus.ON_APPROVAL);
    }

    // 6️⃣ SALES REPORT BY DATE RANGE
    public List<Bill> salesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return billRepository.findByBillDateBetween(startDate, endDate);
    }

    // 8️⃣ PURCHASES REPORT BY DATE RANGE
    public List<Purchase> purchasesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return purchaseRepository.findByPurchaseDateBetween(startDate, endDate);
    }

    // 7️⃣ STOCK REPORT
    public List<Product> getStockReport() {
        return productRepository.findAll();
    }
}
