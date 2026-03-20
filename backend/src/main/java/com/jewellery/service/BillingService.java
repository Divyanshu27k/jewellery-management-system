package com.jewellery.service;

import com.jewellery.dto.CreateBillRequest;
import com.jewellery.dto.CreateBillRequest.BillItemRequest;
import com.jewellery.model.Bill;
import com.jewellery.model.BillItem;
import com.jewellery.model.Inventory;
import com.jewellery.model.Product;
import com.jewellery.repository.BillRepository;
import com.jewellery.repository.CustomerRepository;
import com.jewellery.repository.InventoryRepository;
import com.jewellery.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class BillingService {

        private final BillRepository billRepository;
        private final InventoryRepository inventoryRepository;
        private final ProductRepository productRepository;
        private final CustomerRepository customerRepository;
        private final GoldRateService goldRateService;
        private final InvoicePdfService invoicePdfService;

        public BillingService(BillRepository billRepository,
                        InventoryRepository inventoryRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository,
                        GoldRateService goldRateService,
                        InvoicePdfService invoicePdfService) {
                this.billRepository = billRepository;
                this.inventoryRepository = inventoryRepository;
                this.productRepository = productRepository;
                this.customerRepository = customerRepository;
                this.goldRateService = goldRateService;
                this.invoicePdfService = invoicePdfService;
        }

        /**
         * Preview bill calculation without persisting.
         * Returns a fully calculated Bill object for real-time UI preview.
         */
        public Bill previewBill(CreateBillRequest request) {
                return calculateBill(request, false);
        }

        /**
         * Create and persist a bill with full calculation, stock deduction,
         * and structured invoice number generation.
         */
        @Transactional
        public Bill createBill(CreateBillRequest request) {
                return calculateBill(request, true);
        }

        /**
         * Core calculation engine. When persist=true, saves the bill,
         * updates inventory status to SOLD, and decrements product stock.
         */
        private Bill calculateBill(CreateBillRequest request, boolean persist) {

                // 1. Validate customer
                String customerId = request.getCustomerId();
                customerRepository.findById(customerId)
                                .orElseThrow(() -> new RuntimeException("Customer not found"));

                // 2. Validate items
                List<BillItemRequest> itemRequests = request.getItems();
                if (itemRequests == null || itemRequests.isEmpty()) {
                        throw new RuntimeException("No items selected for billing");
                }

                // 3. Get today's 24K gold rate (per 10g)
                BigDecimal rate24K = goldRateService.getTodayRate24K();

                // 4. Process each item
                List<BillItem> billItems = new ArrayList<>();
                List<String> inventoryIds = new ArrayList<>();
                BigDecimal subtotal = BigDecimal.ZERO;
                BigDecimal wastageTotal = BigDecimal.ZERO;
                BigDecimal discountTotal = BigDecimal.ZERO;

                for (BillItemRequest itemReq : itemRequests) {

                        Inventory inventory = inventoryRepository.findById(itemReq.getInventoryId())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Inventory item not found: " + itemReq.getInventoryId()));

                        if (inventory.getStatus() != Inventory.InventoryStatus.OWNED) {
                                throw new RuntimeException(
                                                "Inventory " + inventory.getId() + " is not available for sale");
                        }

                        Product product = productRepository.findById(inventory.getProductId())
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Product not found for inventory: " + inventory.getId()));

                        if (persist && product.getStockQty() <= 0) {
                                throw new RuntimeException("Product " + product.getProductName() + " is out of stock");
                        }

                        // Purity-based rate derivation: rate = rate24K × (purity / 24)
                        BigDecimal purityFactor = BigDecimal.valueOf(product.getPurity())
                                        .divide(BigDecimal.valueOf(24), 6, RoundingMode.HALF_UP);
                        BigDecimal purityRate = rate24K.multiply(purityFactor).setScale(2, RoundingMode.HALF_UP);

                        // Gold value = weight × purityRate / 10 (rate is per 10g)
                        BigDecimal goldValue = BigDecimal.valueOf(product.getWeight())
                                        .multiply(purityRate)
                                        .divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);

                        // Making charges
                        BigDecimal makingCharges = BigDecimal.valueOf(product.getMakingCharges())
                                        .setScale(2, RoundingMode.HALF_UP);

                        // Wastage: wastageValue = goldValue × (wastagePercent / 100)
                        double wastPct = itemReq.getWastagePercent();
                        BigDecimal wastageValue = goldValue
                                        .multiply(BigDecimal.valueOf(wastPct))
                                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

                        // Per-item discount
                        BigDecimal itemDiscount = itemReq.getDiscount() != null
                                        ? itemReq.getDiscount().setScale(2, RoundingMode.HALF_UP)
                                        : BigDecimal.ZERO;

                        // Item total = goldValue + making + wastage - discount
                        BigDecimal itemTotal = goldValue
                                        .add(makingCharges)
                                        .add(wastageValue)
                                        .subtract(itemDiscount)
                                        .setScale(2, RoundingMode.HALF_UP);

                        // Build BillItem
                        BillItem billItem = new BillItem();
                        billItem.setInventoryId(inventory.getId());
                        billItem.setProductId(product.getId());
                        billItem.setProductName(product.getProductName());
                        billItem.setProductCode(product.getProductCode());
                        billItem.setCategory(product.getCategory());
                        billItem.setWeight(product.getWeight());
                        billItem.setPurity(product.getPurity());
                        billItem.setGoldRateUsed(purityRate);
                        billItem.setGoldValue(goldValue);
                        billItem.setMakingCharges(makingCharges);
                        billItem.setWastagePercent(wastPct);
                        billItem.setWastageValue(wastageValue);
                        billItem.setItemDiscount(itemDiscount);
                        billItem.setItemTotal(itemTotal);
                        billItem.setPurchasePrice(inventory.getPurchaseValue());

                        billItems.add(billItem);
                        inventoryIds.add(inventory.getId());

                        subtotal = subtotal.add(itemTotal);
                        wastageTotal = wastageTotal.add(wastageValue);
                        discountTotal = discountTotal.add(itemDiscount);

                        // Update inventory & stock only when persisting
                        if (persist) {
                                inventory.setStatus(Inventory.InventoryStatus.SOLD);
                                inventoryRepository.save(inventory);

                                product.setStockQty(product.getStockQty() - 1);
                                productRepository.save(product);
                        }
                }

                // 5. Invoice-level discount
                BigDecimal invoiceDiscount = request.getInvoiceDiscount() != null
                                ? request.getInvoiceDiscount().setScale(2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;

                // 6. Taxable amount = subtotal - invoiceDiscount
                BigDecimal taxableAmount = subtotal.subtract(invoiceDiscount).setScale(2, RoundingMode.HALF_UP);

                // 7. GST: CGST 1.5% + SGST 1.5% = 3%
                BigDecimal cgst = taxableAmount.multiply(BigDecimal.valueOf(0.015)).setScale(2, RoundingMode.HALF_UP);
                BigDecimal sgst = taxableAmount.multiply(BigDecimal.valueOf(0.015)).setScale(2, RoundingMode.HALF_UP);
                BigDecimal gstAmount = cgst.add(sgst);

                // 8. Grand total
                BigDecimal totalAmount = taxableAmount.add(gstAmount).setScale(2, RoundingMode.HALF_UP);

                // 9. Build Bill
                Bill bill = new Bill();
                bill.setCustomerId(customerId);
                bill.setItems(billItems);
                bill.setInventoryIds(inventoryIds);
                bill.setGoldRate(rate24K);
                bill.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
                bill.setWastageTotal(wastageTotal.setScale(2, RoundingMode.HALF_UP));
                bill.setDiscountTotal(discountTotal.setScale(2, RoundingMode.HALF_UP));
                bill.setInvoiceDiscount(invoiceDiscount);
                bill.setTaxableAmount(taxableAmount);
                bill.setCgstAmount(cgst);
                bill.setSgstAmount(sgst);
                bill.setGstAmount(gstAmount);
                bill.setTotalAmount(totalAmount);
                bill.setBillDate(LocalDateTime.now());

                if (persist) {
                        // 10. Generate structured invoice number: INV-YYYYMMDD-XXXX
                        bill.setInvoiceNumber(generateInvoiceNumber());
                        Bill savedBill = billRepository.save(bill);

                        // 11. Save PDF to local storage
                        try {
                                invoicePdfService.saveInvoiceAsPdf(savedBill);
                        } catch (Exception e) {
                                // Log error but don't fail the transaction if PDF saving fails
                                // (Better to have the data than lose everything)
                                System.err.println("Failed to save PDF to disk: " + e.getMessage());
                        }

                        return savedBill;
                }

                return bill;
        }

        /**
         * Generate sequential invoice number: INV-YYYYMMDD-XXXX
         */
        private String generateInvoiceNumber() {
                String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
                String prefix = "INV-" + dateStr + "-";
                long count = billRepository.countByInvoiceNumberStartingWith(prefix);
                return prefix + String.format("%04d", count + 1);
        }
}
