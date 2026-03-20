package com.jewellery.service;

import com.jewellery.model.Bill;
import com.jewellery.model.Product;
import com.jewellery.repository.BillRepository;
import com.jewellery.repository.CustomerRepository;
import com.jewellery.repository.ProductRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportPdfService {

    private final BillRepository billRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    private static final String REPORTS_BASE_DIR = "d:/jewellery-management-system/reportes/";

    // Colors matching InvoicePdfService style
    private static final Color PRIMARY = new Color(26, 26, 26);
    private static final Color ACCENT = new Color(183, 144, 62);
    private static final Color HEADER_BG = new Color(245, 243, 238);
    private static final Color ROW_ALT = new Color(250, 249, 247);
    private static final Color BORDER_COLOR = new Color(200, 200, 200);
    private static final Color LIGHT_TEXT = new Color(100, 100, 100);

    public ReportPdfService(BillRepository billRepository,
            ProductRepository productRepository,
            CustomerRepository customerRepository) {
        this.billRepository = billRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    // ==================== SALES REPORT PDF ====================
    public byte[] generateSalesReport(LocalDateTime startDate, LocalDateTime endDate) throws Exception {
        List<Bill> bills;
        if (startDate != null && endDate != null) {
            bills = billRepository.findByBillDateBetween(startDate, endDate);
        } else {
            bills = billRepository.findAll();
        }

        // Sort by date descending
        bills.sort((a, b) -> {
            if (a.getBillDate() == null || b.getBillDate() == null)
                return 0;
            return b.getBillDate().compareTo(a.getBillDate());
        });

        // Build customer lookup
        Map<String, String> customerNames = new HashMap<>();
        for (Bill bill : bills) {
            if (bill.getCustomerId() != null && !customerNames.containsKey(bill.getCustomerId())) {
                customerRepository.findById(bill.getCustomerId())
                        .ifPresent(c -> customerNames.put(c.getId(), c.getName()));
            }
        }

        Document document = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        // Fonts
        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, PRIMARY);
        Font subtitleFont = new Font(Font.HELVETICA, 9, Font.NORMAL, LIGHT_TEXT);
        Font sectionFont = new Font(Font.HELVETICA, 10, Font.BOLD, ACCENT);
        Font tableHeaderFont = new Font(Font.HELVETICA, 8, Font.BOLD, PRIMARY);
        Font tableFont = new Font(Font.HELVETICA, 8, Font.NORMAL, PRIMARY);
        Font totalLabelFont = new Font(Font.HELVETICA, 10, Font.BOLD, PRIMARY);
        Font grandTotalFont = new Font(Font.HELVETICA, 12, Font.BOLD, ACCENT);
        Font footerFont = new Font(Font.HELVETICA, 8, Font.NORMAL, LIGHT_TEXT);

        // ---- HEADER ----
        addReportHeader(document, "SALES REPORT", titleFont, subtitleFont, sectionFont, startDate, endDate);

        // ---- TABLE ----
        PdfPTable table = new PdfPTable(7);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setWidths(new float[] { 0.5f, 2f, 2f, 1.5f, 1.5f, 1.5f, 1.5f });

        String[] headers = { "Sr.", "Invoice No.", "Customer", "Date", "Subtotal", "GST", "Total" };
        for (String header : headers) {
            addHeaderCell(table, header, tableHeaderFont);
        }

        BigDecimal grandSubtotal = BigDecimal.ZERO;
        BigDecimal grandGst = BigDecimal.ZERO;
        BigDecimal grandTotal = BigDecimal.ZERO;

        int sr = 1;
        boolean alt = false;
        for (Bill bill : bills) {
            Color bg = alt ? ROW_ALT : Color.WHITE;
            alt = !alt;

            String invoiceNo = bill.getInvoiceNumber() != null ? bill.getInvoiceNumber() : bill.getId();
            String custName = customerNames.getOrDefault(bill.getCustomerId(), "N/A");
            String date = bill.getBillDate() != null
                    ? bill.getBillDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "N/A";

            BigDecimal subtotal = bill.getSubtotal() != null ? bill.getSubtotal() : BigDecimal.ZERO;
            BigDecimal gst = bill.getGstAmount() != null ? bill.getGstAmount() : BigDecimal.ZERO;
            BigDecimal total = bill.getTotalAmount() != null ? bill.getTotalAmount() : BigDecimal.ZERO;

            grandSubtotal = grandSubtotal.add(subtotal);
            grandGst = grandGst.add(gst);
            grandTotal = grandTotal.add(total);

            addDataCell(table, String.valueOf(sr++), tableFont, Element.ALIGN_CENTER, bg);
            addDataCell(table, invoiceNo, tableFont, Element.ALIGN_LEFT, bg);
            addDataCell(table, custName, tableFont, Element.ALIGN_LEFT, bg);
            addDataCell(table, date, tableFont, Element.ALIGN_CENTER, bg);
            addDataCell(table, "₹" + formatCurrency(subtotal), tableFont, Element.ALIGN_RIGHT, bg);
            addDataCell(table, "₹" + formatCurrency(gst), tableFont, Element.ALIGN_RIGHT, bg);
            addDataCell(table, "₹" + formatCurrency(total), tableFont, Element.ALIGN_RIGHT, bg);
        }

        document.add(table);

        // ---- SUMMARY ----
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(40);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setSpacingBefore(10);

        addSummaryRow(summary, "Total Bills:", String.valueOf(bills.size()), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "Total Subtotal:", "₹ " + formatCurrency(grandSubtotal), totalLabelFont, tableFont,
                null);
        addSummaryRow(summary, "Total GST:", "₹ " + formatCurrency(grandGst), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "GRAND TOTAL:", "₹ " + formatCurrency(grandTotal), grandTotalFont, grandTotalFont,
                HEADER_BG);

        document.add(summary);

        // ---- FOOTER ----
        addReportFooter(document, footerFont);

        document.close();

        // Save to disk
        byte[] pdfData = out.toByteArray();
        saveReport(pdfData, "sales");
        return pdfData;
    }

    // ==================== STOCK REPORT PDF ====================
    public byte[] generateStockReport() throws Exception {
        List<Product> products = productRepository.findAll();

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, PRIMARY);
        Font subtitleFont = new Font(Font.HELVETICA, 9, Font.NORMAL, LIGHT_TEXT);
        Font sectionFont = new Font(Font.HELVETICA, 10, Font.BOLD, ACCENT);
        Font tableHeaderFont = new Font(Font.HELVETICA, 8, Font.BOLD, PRIMARY);
        Font tableFont = new Font(Font.HELVETICA, 8, Font.NORMAL, PRIMARY);
        Font totalLabelFont = new Font(Font.HELVETICA, 10, Font.BOLD, PRIMARY);
        Font grandTotalFont = new Font(Font.HELVETICA, 12, Font.BOLD, ACCENT);
        Font footerFont = new Font(Font.HELVETICA, 8, Font.NORMAL, LIGHT_TEXT);

        addReportHeader(document, "STOCK REPORT", titleFont, subtitleFont, sectionFont, null, null);

        // Group products by category
        Map<String, List<Product>> byCategory = products.stream()
                .collect(Collectors.groupingBy(p -> p.getCategory() != null ? p.getCategory() : "Uncategorized"));

        // ---- CATEGORY SUMMARY TABLE ----
        Paragraph catTitle = new Paragraph("Category Summary", sectionFont);
        catTitle.setSpacingBefore(10);
        catTitle.setSpacingAfter(5);
        document.add(catTitle);

        PdfPTable catTable = new PdfPTable(4);
        catTable.setWidthPercentage(100);
        catTable.setWidths(new float[] { 2.5f, 1.5f, 1.5f, 1.5f });

        String[] catHeaders = { "Category", "Total Products", "In Stock (Qty)", "Low Stock (<= 5)" };
        for (String h : catHeaders) {
            addHeaderCell(catTable, h, tableHeaderFont);
        }

        int totalProducts = 0;
        int totalInStock = 0;
        int totalLow = 0;
        boolean alt = false;

        for (Map.Entry<String, List<Product>> entry : byCategory.entrySet()) {
            Color bg = alt ? ROW_ALT : Color.WHITE;
            alt = !alt;

            List<Product> catProducts = entry.getValue();
            int catTotal = catProducts.size();
            int catInStock = catProducts.stream().mapToInt(Product::getStockQty).sum();
            int catLow = (int) catProducts.stream()
                    .filter(p -> p.getStockQty() <= 5).count();

            totalProducts += catTotal;
            totalInStock += catInStock;
            totalLow += catLow;

            addDataCell(catTable, entry.getKey(), tableFont, Element.ALIGN_LEFT, bg);
            addDataCell(catTable, String.valueOf(catTotal), tableFont, Element.ALIGN_CENTER, bg);
            addDataCell(catTable, String.valueOf(catInStock), tableFont, Element.ALIGN_CENTER, bg);
            addDataCell(catTable, String.valueOf(catLow), tableFont, Element.ALIGN_CENTER, bg);
        }

        document.add(catTable);

        // Summary totals
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(40);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setSpacingBefore(10);

        addSummaryRow(summary, "Total Products:", String.valueOf(totalProducts), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "Total In Stock:", String.valueOf(totalInStock), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "Low Stock Items:", String.valueOf(totalLow), grandTotalFont, grandTotalFont, HEADER_BG);

        document.add(summary);

        // ---- DETAILED PRODUCT TABLE ----
        document.newPage();
        Paragraph detailTitle = new Paragraph("Detailed Product List", sectionFont);
        detailTitle.setSpacingBefore(10);
        detailTitle.setSpacingAfter(5);
        document.add(detailTitle);

        PdfPTable detailTable = new PdfPTable(6);
        detailTable.setWidthPercentage(100);
        detailTable.setWidths(new float[] { 0.5f, 2.5f, 1.5f, 1.5f, 1f, 1f });

        String[] detailHeaders = { "Sr.", "Product Name", "Code", "Category", "Purity", "Stock Qty" };
        for (String h : detailHeaders) {
            addHeaderCell(detailTable, h, tableHeaderFont);
        }

        int sr = 1;
        alt = false;
        for (Product p : products) {
            Color bg = alt ? ROW_ALT : Color.WHITE;
            alt = !alt;

            addDataCell(detailTable, String.valueOf(sr++), tableFont, Element.ALIGN_CENTER, bg);
            addDataCell(detailTable, p.getProductName() != null ? p.getProductName() : "N/A", tableFont,
                    Element.ALIGN_LEFT, bg);
            addDataCell(detailTable, p.getProductCode() != null ? p.getProductCode() : "N/A", tableFont,
                    Element.ALIGN_LEFT, bg);
            addDataCell(detailTable, p.getCategory() != null ? p.getCategory() : "N/A", tableFont, Element.ALIGN_LEFT,
                    bg);
            addDataCell(detailTable, p.getPurity() + "K", tableFont,
                    Element.ALIGN_CENTER, bg);

            int stockQty = p.getStockQty();
            PdfPCell qtyCell = new PdfPCell(new Phrase(String.valueOf(stockQty), tableFont));
            qtyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            qtyCell.setPadding(4);
            qtyCell.setBackgroundColor(stockQty <= 5 ? new Color(255, 235, 235) : bg);
            qtyCell.setBorderColor(BORDER_COLOR);
            qtyCell.setBorderWidth(0.5f);
            detailTable.addCell(qtyCell);
        }

        document.add(detailTable);

        addReportFooter(document, footerFont);

        document.close();

        byte[] pdfData = out.toByteArray();
        saveReport(pdfData, "stock");
        return pdfData;
    }

    // ==================== GST REPORT PDF ====================
    public byte[] generateGstReport(LocalDateTime startDate, LocalDateTime endDate) throws Exception {
        List<Bill> bills;
        if (startDate != null && endDate != null) {
            bills = billRepository.findByBillDateBetween(startDate, endDate);
        } else {
            bills = billRepository.findAll();
        }

        // Group by month
        Map<String, BigDecimal[]> gstByMonth = new LinkedHashMap<>();
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");

        // Sort bills by date
        bills.sort((a, b) -> {
            if (a.getBillDate() == null || b.getBillDate() == null)
                return 0;
            return a.getBillDate().compareTo(b.getBillDate());
        });

        for (Bill bill : bills) {
            if (bill.getBillDate() == null)
                continue;
            String month = bill.getBillDate().format(monthFormatter);

            BigDecimal[] values = gstByMonth.computeIfAbsent(month, k -> new BigDecimal[] {
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
            });

            BigDecimal taxable = bill.getTaxableAmount() != null ? bill.getTaxableAmount()
                    : (bill.getSubtotal() != null ? bill.getSubtotal() : BigDecimal.ZERO);
            BigDecimal cgst = bill.getCgstAmount() != null ? bill.getCgstAmount() : BigDecimal.ZERO;
            BigDecimal sgst = bill.getSgstAmount() != null ? bill.getSgstAmount() : BigDecimal.ZERO;
            BigDecimal total = bill.getTotalAmount() != null ? bill.getTotalAmount() : BigDecimal.ZERO;

            values[0] = values[0].add(taxable); // Taxable
            values[1] = values[1].add(cgst); // CGST
            values[2] = values[2].add(sgst); // SGST
            values[3] = values[3].add(total); // Total
        }

        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD, PRIMARY);
        Font subtitleFont = new Font(Font.HELVETICA, 9, Font.NORMAL, LIGHT_TEXT);
        Font sectionFont = new Font(Font.HELVETICA, 10, Font.BOLD, ACCENT);
        Font tableHeaderFont = new Font(Font.HELVETICA, 8, Font.BOLD, PRIMARY);
        Font tableFont = new Font(Font.HELVETICA, 8, Font.NORMAL, PRIMARY);
        Font totalLabelFont = new Font(Font.HELVETICA, 10, Font.BOLD, PRIMARY);
        Font grandTotalFont = new Font(Font.HELVETICA, 12, Font.BOLD, ACCENT);
        Font footerFont = new Font(Font.HELVETICA, 8, Font.NORMAL, LIGHT_TEXT);

        addReportHeader(document, "GST REPORT", titleFont, subtitleFont, sectionFont, startDate, endDate);

        // ---- TABLE ----
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);
        table.setWidths(new float[] { 2f, 2f, 1.5f, 1.5f, 2f });

        String[] headers = { "Month", "Taxable Amount", "CGST (1.5%)", "SGST (1.5%)", "Total (incl. GST)" };
        for (String h : headers) {
            addHeaderCell(table, h, tableHeaderFont);
        }

        BigDecimal totalTaxable = BigDecimal.ZERO;
        BigDecimal totalCgst = BigDecimal.ZERO;
        BigDecimal totalSgst = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;

        boolean alt = false;
        for (Map.Entry<String, BigDecimal[]> entry : gstByMonth.entrySet()) {
            Color bg = alt ? ROW_ALT : Color.WHITE;
            alt = !alt;

            BigDecimal[] v = entry.getValue();
            totalTaxable = totalTaxable.add(v[0]);
            totalCgst = totalCgst.add(v[1]);
            totalSgst = totalSgst.add(v[2]);
            totalAmount = totalAmount.add(v[3]);

            addDataCell(table, entry.getKey(), tableFont, Element.ALIGN_LEFT, bg);
            addDataCell(table, "₹" + formatCurrency(v[0]), tableFont, Element.ALIGN_RIGHT, bg);
            addDataCell(table, "₹" + formatCurrency(v[1]), tableFont, Element.ALIGN_RIGHT, bg);
            addDataCell(table, "₹" + formatCurrency(v[2]), tableFont, Element.ALIGN_RIGHT, bg);
            addDataCell(table, "₹" + formatCurrency(v[3]), tableFont, Element.ALIGN_RIGHT, bg);
        }

        document.add(table);

        // ---- SUMMARY ----
        PdfPTable summary = new PdfPTable(2);
        summary.setWidthPercentage(45);
        summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
        summary.setSpacingBefore(10);

        addSummaryRow(summary, "Total Taxable:", "₹ " + formatCurrency(totalTaxable), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "Total CGST:", "₹ " + formatCurrency(totalCgst), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "Total SGST:", "₹ " + formatCurrency(totalSgst), totalLabelFont, tableFont, null);
        addSummaryRow(summary, "GRAND TOTAL:", "₹ " + formatCurrency(totalAmount), grandTotalFont, grandTotalFont,
                HEADER_BG);

        document.add(summary);

        addReportFooter(document, footerFont);

        document.close();

        byte[] pdfData = out.toByteArray();
        saveReport(pdfData, "gst");
        return pdfData;
    }

    // ==================== SHARED HELPER METHODS ====================

    private void addReportHeader(Document document, String title, Font titleFont, Font subtitleFont,
            Font sectionFont, LocalDateTime startDate, LocalDateTime endDate) throws DocumentException {

        Paragraph shopName = new Paragraph("JEWELBOOK", titleFont);
        shopName.setAlignment(Element.ALIGN_CENTER);
        document.add(shopName);

        Paragraph tagline = new Paragraph("Jewellery Management System",
                new Font(Font.HELVETICA, 8, Font.ITALIC, ACCENT));
        tagline.setAlignment(Element.ALIGN_CENTER);
        document.add(tagline);

        // Gold separator
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell sepCell = new PdfPCell();
        sepCell.setBorderWidth(0);
        sepCell.setBorderWidthBottom(2);
        sepCell.setBorderColorBottom(ACCENT);
        sepCell.setFixedHeight(4);
        separator.addCell(sepCell);
        document.add(separator);

        // Report title
        Paragraph reportTitle = new Paragraph(title, sectionFont);
        reportTitle.setAlignment(Element.ALIGN_CENTER);
        reportTitle.setSpacingBefore(8);
        reportTitle.setSpacingAfter(4);
        document.add(reportTitle);

        // Date range
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String dateStr;
        if (startDate != null && endDate != null) {
            dateStr = "Period: " + startDate.format(fmt) + " to " + endDate.format(fmt);
        } else {
            dateStr = "Period: All Time";
        }

        Paragraph datePara = new Paragraph(dateStr, subtitleFont);
        datePara.setAlignment(Element.ALIGN_CENTER);
        datePara.setSpacingAfter(4);
        document.add(datePara);

        // Generated at
        Paragraph genAt = new Paragraph(
                "Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")),
                subtitleFont);
        genAt.setAlignment(Element.ALIGN_CENTER);
        genAt.setSpacingAfter(8);
        document.add(genAt);
    }

    private void addReportFooter(Document document, Font footerFont) throws DocumentException {
        Paragraph footer = new Paragraph(
                "This is a system-generated report from JEWELBOOK. No signature required.",
                footerFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(HEADER_BG);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_COLOR);
        cell.setBorderWidth(0.5f);
        table.addCell(cell);
    }

    private void addDataCell(PdfPTable table, String content, Font font, int alignment, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(content, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(4);
        cell.setBackgroundColor(bg);
        cell.setBorderColor(BORDER_COLOR);
        cell.setBorderWidth(0.5f);
        table.addCell(cell);
    }

    private void addSummaryRow(PdfPTable table, String label, String value,
            Font labelFont, Font valueFont, Color bg) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        labelCell.setPadding(5);
        labelCell.setBorderColor(BORDER_COLOR);
        labelCell.setBorderWidth(0.5f);
        if (bg != null)
            labelCell.setBackgroundColor(bg);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPadding(5);
        valueCell.setBorderColor(BORDER_COLOR);
        valueCell.setBorderWidth(0.5f);
        if (bg != null)
            valueCell.setBackgroundColor(bg);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private void saveReport(byte[] pdfData, String type) {
        try {
            String dirPath = REPORTS_BASE_DIR + type + "/";
            File dir = new File(dirPath);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = type + "_report_" + timestamp + ".pdf";
            String filePath = dirPath + filename;

            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                fos.write(pdfData);
            }
        } catch (Exception e) {
            // Log but don't fail the PDF generation
            System.err.println("Failed to save report to disk: " + e.getMessage());
        }
    }

    private String formatCurrency(BigDecimal value) {
        if (value == null)
            return "0.00";
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
