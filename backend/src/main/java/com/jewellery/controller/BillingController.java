package com.jewellery.controller;

import com.jewellery.dto.CreateBillRequest;
import com.jewellery.model.Bill;
import com.jewellery.repository.BillRepository;
import com.jewellery.service.BillingService;
import com.jewellery.service.InvoicePdfService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/billing")
public class BillingController {

    private final BillingService billingService;
    private final BillRepository billRepository;
    private final InvoicePdfService invoicePdfService;

    public BillingController(BillingService billingService,
            BillRepository billRepository, InvoicePdfService invoicePdfService) {
        this.billingService = billingService;
        this.billRepository = billRepository;
        this.invoicePdfService = invoicePdfService;
    }

    // 1️⃣ CREATE BILL (SALE) — Enhanced with full request body
    @PostMapping
    public ResponseEntity<Bill> createBill(@RequestBody CreateBillRequest request) {
        Bill bill = billingService.createBill(request);
        return ResponseEntity.ok(bill);
    }

    // 2️⃣ PREVIEW BILL — Calculate without persisting (for real-time UI)
    @PostMapping("/preview")
    public ResponseEntity<Bill> previewBill(@RequestBody CreateBillRequest request) {
        Bill bill = billingService.previewBill(request);
        return ResponseEntity.ok(bill);
    }

    // 3️⃣ GET ALL BILLS (FULL SALES HISTORY)
    @GetMapping
    public ResponseEntity<List<Bill>> getAllBills() {
        return ResponseEntity.ok(billRepository.findAll());
    }

    // 4️⃣ GET BILL BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Bill> getBillById(@PathVariable("id") String id) {
        return billRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 5️⃣ GET BILLS BY CUSTOMER
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Bill>> getBillsByCustomer(
            @PathVariable("customerId") String customerId) {
        return ResponseEntity.ok(
                billRepository.findByCustomerId(customerId));
    }

    // 6️⃣ DOWNLOAD PDF INVOICE
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable("id") String id) throws Exception {

        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        String filename = bill.getInvoiceNumber() != null
                ? bill.getInvoiceNumber() + ".pdf"
                : "invoice-" + bill.getId() + ".pdf";

        byte[] pdf;

        // Try to load from disk first
        if (invoicePdfService.existsOnDisk(filename)) {
            pdf = invoicePdfService.getInvoiceFromDisk(filename);
        } else {
            // Fallback to on-the-fly generation for legacy bills
            pdf = invoicePdfService.generateInvoice(bill);
        }

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=" + filename)
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
}
