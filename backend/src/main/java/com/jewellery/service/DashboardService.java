package com.jewellery.service;

import com.jewellery.dto.*;
import com.jewellery.model.Inventory;
import com.jewellery.model.PurchaseStatus;
import com.jewellery.model.PurchaseType;
import com.jewellery.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

        private final BillRepository billRepository;
        private final PurchaseRepository purchaseRepository;
        private final ProductRepository productRepository;
        private final CustomerRepository customerRepository;
        private final GoldRateService goldRateService;
        private final InventoryRepository inventoryRepository;
        private final VendorRepository vendorRepository;

        public DashboardService(
                        BillRepository billRepository,
                        PurchaseRepository purchaseRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository,
                        GoldRateService goldRateService,
                        InventoryRepository inventoryRepository, VendorRepository vendorRepository) {
                this.billRepository = billRepository;
                this.purchaseRepository = purchaseRepository;
                this.productRepository = productRepository;
                this.customerRepository = customerRepository;
                this.goldRateService = goldRateService;
                this.inventoryRepository = inventoryRepository;
                this.vendorRepository = vendorRepository;
        }

        public DashboardSummaryDTO getSummary() {

                DashboardSummaryDTO dto = new DashboardSummaryDTO();

                // Total Sales
                BigDecimal totalSales = billRepository.findAll()
                                .stream()
                                .map(b -> b.getTotalAmount())
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Total Purchases
                BigDecimal totalPurchases = purchaseRepository.findAll()
                                .stream()
                                .filter(p -> p.getFinalAmount() != null)
                                .map(p -> p.getFinalAmount())
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // Estimated Profit
                BigDecimal profit = totalSales.subtract(totalPurchases);

                dto.setTotalSales(totalSales);
                dto.setTotalPurchases(totalPurchases);
                dto.setEstimatedProfit(profit);

                dto.setTodayGoldRate(goldRateService.getTodayRate24K());

                dto.setTotalProducts(productRepository.count());
                dto.setTotalCustomers(customerRepository.count());

                dto.setPendingJangad(
                                purchaseRepository
                                                .findByPurchaseTypeAndStatus(
                                                                PurchaseType.JANGAD,
                                                                PurchaseStatus.ON_APPROVAL)
                                                .size());

                return dto;
        }

        public List<MonthlySalesDTO> getMonthlySales() {

                Map<Month, BigDecimal> monthlyMap = billRepository.findAll()
                                .stream()
                                .collect(Collectors.groupingBy(
                                                bill -> bill.getBillDate().getMonth(),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                bill -> bill.getTotalAmount(),
                                                                BigDecimal::add)));

                return Arrays.stream(Month.values())
                                .map(month -> new MonthlySalesDTO(
                                                month.toString(),
                                                monthlyMap.getOrDefault(month, BigDecimal.ZERO)))
                                .toList();
        }

        public List<TopProductDTO> getTopSellingProducts() {

                Map<String, Long> productSalesMap = billRepository.findAll()
                                .stream()
                                .flatMap(bill -> bill.getInventoryIds().stream())
                                .map(inventoryId -> inventoryRepository.findById(inventoryId).orElse(null))
                                .filter(Objects::nonNull)
                                .collect(Collectors.groupingBy(
                                                inventory -> inventory.getProductId(),
                                                Collectors.counting()));

                return productSalesMap.entrySet()
                                .stream()
                                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                                .limit(5)
                                .map(entry -> {
                                        String productName = productRepository.findById(entry.getKey())
                                                        .map(p -> p.getProductName())
                                                        .orElse("Unknown");
                                        return new TopProductDTO(productName, entry.getValue());
                                })
                                .toList();
        }

        public BigDecimal getTotalInventoryValue() {

                return inventoryRepository.findAll()
                                .stream()
                                .filter(inv -> inv.getStatus() == Inventory.InventoryStatus.OWNED)
                                .map(inv -> inv.getPurchaseValue() == null
                                                ? BigDecimal.ZERO
                                                : inv.getPurchaseValue())
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        public long getLowStockCount() {

                return productRepository.findAll()
                                .stream()
                                .filter(product -> product.getStockQty() <= 5)
                                .count();
        }

        public List<InventoryCategoryValueDTO> getInventoryValueByCategory() {

                return inventoryRepository.findAll()
                                .stream()
                                .filter(inv -> inv.getStatus() == Inventory.InventoryStatus.OWNED)
                                .collect(Collectors.groupingBy(
                                                inv -> productRepository.findById(inv.getProductId())
                                                                .map(p -> p.getCategory())
                                                                .orElse("Unknown"),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                inv -> inv.getPurchaseValue() == null
                                                                                ? BigDecimal.ZERO
                                                                                : inv.getPurchaseValue(),
                                                                BigDecimal::add)))
                                .entrySet()
                                .stream()
                                .map(entry -> new InventoryCategoryValueDTO(
                                                entry.getKey(),
                                                entry.getValue()))
                                .toList();
        }

        public List<MonthlyProfitDTO> getMonthlyProfit() {

                // 1️⃣ Monthly Sales
                Map<Month, BigDecimal> salesMap = billRepository.findAll()
                                .stream()
                                .collect(Collectors.groupingBy(
                                                bill -> bill.getBillDate().getMonth(),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                bill -> bill.getTotalAmount(),
                                                                BigDecimal::add)));

                // 2️⃣ Monthly Purchases
                Map<Month, BigDecimal> purchaseMap = purchaseRepository.findAll()
                                .stream()
                                .filter(p -> p.getFinalAmount() != null)
                                .collect(Collectors.groupingBy(
                                                purchase -> purchase.getPurchaseDate().getMonth(),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                purchase -> purchase.getFinalAmount(),
                                                                BigDecimal::add)));

                // 3️⃣ Calculate Profit for All Months
                return Arrays.stream(Month.values())
                                .map(month -> {
                                        BigDecimal sales = salesMap.getOrDefault(month, BigDecimal.ZERO);
                                        BigDecimal purchases = purchaseMap.getOrDefault(month, BigDecimal.ZERO);
                                        BigDecimal profit = sales.subtract(purchases);

                                        return new MonthlyProfitDTO(month.toString(), profit);
                                })
                                .toList();
        }

        public List<VendorPurchaseDTO> getVendorPurchaseDistribution() {

                return purchaseRepository.findAll()
                                .stream()
                                .filter(p -> p.getFinalAmount() != null)
                                .filter(p -> p.getVendorId() != null)
                                .collect(Collectors.groupingBy(
                                                p -> vendorRepository.findById(p.getVendorId())
                                                                .map(v -> v.getVendorName())
                                                                .orElse("Unknown"),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                p -> p.getFinalAmount(),
                                                                BigDecimal::add)))
                                .entrySet()
                                .stream()
                                .map(entry -> new VendorPurchaseDTO(
                                                entry.getKey(),
                                                entry.getValue()))
                                .toList();
        }

        public List<TopCustomerDTO> getTopCustomers() {

                Map<String, BigDecimal> customerSpending = billRepository.findAll()
                                .stream()
                                .filter(bill -> bill.getCustomerId() != null)
                                .collect(Collectors.groupingBy(
                                                bill -> bill.getCustomerId(),
                                                Collectors.reducing(
                                                                BigDecimal.ZERO,
                                                                bill -> bill.getTotalAmount(),
                                                                BigDecimal::add)));

                return customerSpending.entrySet()
                                .stream()
                                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                                .limit(5)
                                .map(entry -> {
                                        String customerName = customerRepository.findById(entry.getKey())
                                                        .map(c -> c.getName())
                                                        .orElse("Unknown");
                                        return new TopCustomerDTO(customerName, entry.getValue());
                                })
                                .toList();
        }

}
