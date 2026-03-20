package com.jewellery.controller;

import com.jewellery.model.Bill;
import com.jewellery.model.Product;
import com.jewellery.model.Purchase;
import com.jewellery.service.ReportsService;
import com.jewellery.service.ReportPdfService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportsController {

    private final ReportsService reportsService;
    private final ReportPdfService reportPdfService;

    public ReportsController(ReportsService reportsService, ReportPdfService reportPdfService) {
        this.reportsService = reportsService;
        this.reportPdfService = reportPdfService;
    }

    @GetMapping("/sales/summary")
    public Map<String, Object> salesSummary(org.springframework.security.core.Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        return reportsService.salesSummary(isAdmin);
    }

    @GetMapping("/sales")
    public List<Bill> allSales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        if (startDate != null && endDate != null) {
            return reportsService.salesByDateRange(startDate, endDate);
        }
        return reportsService.allSales();
    }

    @GetMapping("/sales/customer/{customerId}")
    public List<Bill> salesByCustomer(@PathVariable("customerId") String customerId) {
        return reportsService.salesByCustomer(customerId);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/purchases/vendor/{vendorId}")
    public List<Purchase> purchasesByVendor(@PathVariable("vendorId") String vendorId) {
        return reportsService.purchasesByVendor(vendorId);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/jangad/pending")
    public List<Purchase> pendingJangad() {
        return reportsService.pendingJangad();
    }

    @GetMapping("/stock")
    public List<Product> getStockReport() {
        return reportsService.getStockReport();
    }

    @GetMapping("/gst")
    public List<Bill> getGstReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        if (startDate != null && endDate != null) {
            return reportsService.salesByDateRange(startDate, endDate);
        }
        return reportsService.allSales();
    }

    // ==================== PDF EXPORT ENDPOINTS ====================

    @PostMapping("/export/sales")
    public ResponseEntity<byte[]> exportSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate)
            throws Exception {

        byte[] pdf = reportPdfService.generateSalesReport(startDate, endDate);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=sales_report.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }

    @PostMapping("/export/stock")
    public ResponseEntity<byte[]> exportStockReport() throws Exception {
        byte[] pdf = reportPdfService.generateStockReport();
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=stock_report.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }

    @PostMapping("/export/gst")
    public ResponseEntity<byte[]> exportGstReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate)
            throws Exception {

        byte[] pdf = reportPdfService.generateGstReport(startDate, endDate);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=gst_report.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
}
