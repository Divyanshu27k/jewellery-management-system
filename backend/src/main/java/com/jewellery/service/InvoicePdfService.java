package com.jewellery.service;

import com.jewellery.model.Bill;
import com.jewellery.model.BillItem;
import com.jewellery.model.Customer;
import com.jewellery.repository.CustomerRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;

import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Service
public class InvoicePdfService {

        private final CustomerRepository customerRepository;
        private static final String INVOICE_DIR = "d:/jewellery-management-system/invoice/";

        public InvoicePdfService(CustomerRepository customerRepository) {
                this.customerRepository = customerRepository;
        }

        // Colors
        private static final Color PRIMARY = new Color(26, 26, 26);
        private static final Color ACCENT = new Color(183, 144, 62); // Gold
        private static final Color HEADER_BG = new Color(245, 243, 238);
        private static final Color ROW_ALT = new Color(250, 249, 247);
        private static final Color BORDER_COLOR = new Color(200, 200, 200);
        private static final Color LIGHT_TEXT = new Color(100, 100, 100);

        public byte[] generateInvoice(Bill bill) throws Exception {

                Document document = new Document(PageSize.A4, 36, 36, 36, 36);
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                PdfWriter.getInstance(document, out);
                document.open();

                // Fonts
                Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD, PRIMARY);
                Font subtitleFont = new Font(Font.HELVETICA, 9, Font.NORMAL, LIGHT_TEXT);
                Font labelFont = new Font(Font.HELVETICA, 8, Font.BOLD, PRIMARY);
                Font valueFont = new Font(Font.HELVETICA, 9, Font.NORMAL, PRIMARY);
                Font tableHeaderFont = new Font(Font.HELVETICA, 7, Font.BOLD, PRIMARY);
                Font tableFont = new Font(Font.HELVETICA, 7, Font.NORMAL, PRIMARY);
                Font totalLabelFont = new Font(Font.HELVETICA, 9, Font.BOLD, PRIMARY);
                Font grandTotalFont = new Font(Font.HELVETICA, 11, Font.BOLD, ACCENT);
                Font sectionFont = new Font(Font.HELVETICA, 10, Font.BOLD, ACCENT);
                Font footerFont = new Font(Font.HELVETICA, 8, Font.NORMAL, LIGHT_TEXT);

                // ==================== COMPANY HEADER ====================
                Paragraph shopName = new Paragraph("JEWELBOOK", titleFont);
                shopName.setAlignment(Element.ALIGN_CENTER);
                document.add(shopName);

                Paragraph tagline = new Paragraph("Jewellery Management System",
                                new Font(Font.HELVETICA, 8, Font.ITALIC, ACCENT));
                tagline.setAlignment(Element.ALIGN_CENTER);
                document.add(tagline);

                Paragraph contactInfo = new Paragraph(
                                "Rajkot, Gujarat, India\n" +
                                                "GSTIN: 24ABCDE1234F1Z5 | Phone: +91 98765 43210 | Email: info@jewelbook.com",
                                subtitleFont);
                contactInfo.setAlignment(Element.ALIGN_CENTER);
                contactInfo.setSpacingAfter(6);
                document.add(contactInfo);

                // Gold line separator
                PdfPTable separator = new PdfPTable(1);
                separator.setWidthPercentage(100);
                PdfPCell sepCell = new PdfPCell();
                sepCell.setBorderWidth(0);
                sepCell.setBorderWidthBottom(2);
                sepCell.setBorderColorBottom(ACCENT);
                sepCell.setFixedHeight(4);
                separator.addCell(sepCell);
                document.add(separator);

                // ==================== TAX INVOICE TITLE ====================
                Paragraph invoiceTitle = new Paragraph("TAX INVOICE", sectionFont);
                invoiceTitle.setAlignment(Element.ALIGN_CENTER);
                invoiceTitle.setSpacingBefore(8);
                invoiceTitle.setSpacingAfter(8);
                document.add(invoiceTitle);

                // ==================== INVOICE & CUSTOMER INFO ====================
                PdfPTable infoTable = new PdfPTable(2);
                infoTable.setWidthPercentage(100);
                infoTable.setWidths(new float[] { 1, 1 });
                infoTable.setSpacingAfter(10);

                // Left - Invoice details
                String invoiceNo = bill.getInvoiceNumber() != null ? bill.getInvoiceNumber() : bill.getId();
                String billDate = bill.getBillDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

                PdfPCell leftInfo = new PdfPCell();
                leftInfo.setBorderWidth(0);
                leftInfo.addElement(createLabelValue("Invoice No:", invoiceNo, labelFont, valueFont));
                leftInfo.addElement(createLabelValue("Date:", billDate, labelFont, valueFont));
                leftInfo.addElement(createLabelValue("Gold Rate (24K):",
                                "₹ " + formatCurrency(bill.getGoldRate()) + " /10g", labelFont, valueFont));
                infoTable.addCell(leftInfo);

                // Right - Customer details
                PdfPCell rightInfo = new PdfPCell();
                rightInfo.setBorderWidth(0);
                rightInfo.setHorizontalAlignment(Element.ALIGN_RIGHT);

                Customer customer = customerRepository.findById(bill.getCustomerId()).orElse(null);
                if (customer != null) {
                        rightInfo.addElement(createLabelValue("Customer:", customer.getName(), labelFont, valueFont));
                        if (customer.getPhone() != null) {
                                rightInfo.addElement(
                                                createLabelValue("Phone:", customer.getPhone(), labelFont, valueFont));
                        }
                        if (customer.getAddress() != null) {
                                rightInfo.addElement(createLabelValue("Address:", customer.getAddress(), labelFont,
                                                valueFont));
                        }
                } else {
                        rightInfo.addElement(
                                        createLabelValue("Customer ID:", bill.getCustomerId(), labelFont, valueFont));
                }
                infoTable.addCell(rightInfo);

                document.add(infoTable);

                // ==================== ITEM TABLE ====================
                PdfPTable table = new PdfPTable(11);
                table.setWidthPercentage(100);
                table.setSpacingBefore(5);
                table.setSpacingAfter(8);
                float[] columnWidths = { 0.6f, 2.5f, 1f, 0.8f, 1.2f, 1.3f, 1f, 0.8f, 1f, 0.8f, 1.3f };
                table.setWidths(columnWidths);

                String[] headers = { "Sr", "Item", "Weight(g)", "Purity", "Rate/10g", "Gold Value", "Making", "Wast%",
                                "Wastage", "Disc.", "Total" };
                for (String header : headers) {
                        PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                        cell.setBackgroundColor(HEADER_BG);
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        cell.setPadding(5);
                        cell.setBorderColor(BORDER_COLOR);
                        cell.setBorderWidth(0.5f);
                        table.addCell(cell);
                }

                int sr = 1;
                boolean alt = false;
                for (BillItem item : bill.getItems()) {
                        Color bg = alt ? ROW_ALT : Color.WHITE;
                        alt = !alt;

                        addTableCell(table, String.valueOf(sr++), tableFont, Element.ALIGN_CENTER, bg);
                        addTableCell(table, item.getProductName(), tableFont, Element.ALIGN_LEFT, bg);
                        addTableCell(table, String.format("%.3f", item.getWeight()), tableFont, Element.ALIGN_RIGHT,
                                        bg);
                        addTableCell(table, String.format("%.0fK", item.getPurity()), tableFont, Element.ALIGN_CENTER,
                                        bg);
                        addTableCell(table, "₹" + formatCurrency(item.getGoldRateUsed()), tableFont,
                                        Element.ALIGN_RIGHT, bg);
                        addTableCell(table, "₹" + formatCurrency(item.getGoldValue()), tableFont, Element.ALIGN_RIGHT,
                                        bg);
                        addTableCell(table, "₹" + formatCurrency(item.getMakingCharges()), tableFont,
                                        Element.ALIGN_RIGHT, bg);
                        addTableCell(table,
                                        item.getWastagePercent() > 0 ? String.format("%.1f%%", item.getWastagePercent())
                                                        : "-",
                                        tableFont, Element.ALIGN_CENTER, bg);
                        addTableCell(table,
                                        item.getWastageValue().compareTo(BigDecimal.ZERO) > 0
                                                        ? "₹" + formatCurrency(item.getWastageValue())
                                                        : "-",
                                        tableFont, Element.ALIGN_RIGHT, bg);
                        addTableCell(table,
                                        item.getItemDiscount().compareTo(BigDecimal.ZERO) > 0
                                                        ? "₹" + formatCurrency(item.getItemDiscount())
                                                        : "-",
                                        tableFont, Element.ALIGN_RIGHT, bg);
                        addTableCell(table, "₹" + formatCurrency(item.getItemTotal()), tableFont, Element.ALIGN_RIGHT,
                                        bg);
                }

                document.add(table);

                // ==================== SUMMARY SECTION ====================
                PdfPTable summary = new PdfPTable(2);
                summary.setWidthPercentage(45);
                summary.setHorizontalAlignment(Element.ALIGN_RIGHT);
                summary.setSpacingBefore(5);

                addSummaryRow(summary, "Subtotal:", "₹ " + formatCurrency(bill.getSubtotal()), totalLabelFont,
                                valueFont, null);

                if (bill.getInvoiceDiscount() != null && bill.getInvoiceDiscount().compareTo(BigDecimal.ZERO) > 0) {
                        addSummaryRow(summary, "Invoice Discount:", "- ₹ " + formatCurrency(bill.getInvoiceDiscount()),
                                        totalLabelFont, valueFont, null);
                }

                addSummaryRow(summary, "Taxable Amount:", "₹ " + formatCurrency(bill.getTaxableAmount()),
                                totalLabelFont, valueFont, null);
                addSummaryRow(summary, "CGST (1.5%):", "₹ " + formatCurrency(bill.getCgstAmount()), totalLabelFont,
                                valueFont, null);
                addSummaryRow(summary, "SGST (1.5%):", "₹ " + formatCurrency(bill.getSgstAmount()), totalLabelFont,
                                valueFont, null);

                // Grand Total with gold background
                addSummaryRow(summary, "GRAND TOTAL:", "₹ " + formatCurrency(bill.getTotalAmount()), grandTotalFont,
                                grandTotalFont, HEADER_BG);

                document.add(summary);

                // ==================== FOOTER ====================
                document.add(new Paragraph(" "));

                // Terms
                Paragraph terms = new Paragraph("Terms & Conditions:", labelFont);
                terms.setSpacingBefore(15);
                document.add(terms);

                Paragraph termsBody = new Paragraph(
                                "1. Goods once sold will not be taken back.\n" +
                                                "2. Exchange is allowed as per store policy.\n" +
                                                "3. Please retain this invoice for warranty claims.",
                                footerFont);
                termsBody.setSpacingAfter(15);
                document.add(termsBody);

                // Signature section
                PdfPTable sigTable = new PdfPTable(2);
                sigTable.setWidthPercentage(100);
                sigTable.setSpacingBefore(20);

                PdfPCell custSig = new PdfPCell();
                custSig.setBorderWidth(0);
                custSig.setBorderWidthTop(1);
                custSig.setBorderColorTop(BORDER_COLOR);
                custSig.addElement(new Paragraph("Customer Signature", footerFont));
                sigTable.addCell(custSig);

                PdfPCell authSig = new PdfPCell();
                authSig.setBorderWidth(0);
                authSig.setBorderWidthTop(1);
                authSig.setBorderColorTop(BORDER_COLOR);
                authSig.setHorizontalAlignment(Element.ALIGN_RIGHT);
                Paragraph authText = new Paragraph("For JEWELBOOK\nAuthorized Signatory", footerFont);
                authText.setAlignment(Element.ALIGN_RIGHT);
                authSig.addElement(authText);
                sigTable.addCell(authSig);

                document.add(sigTable);

                // Thank you
                Paragraph thankYou = new Paragraph("Thank you for your purchase! Visit again.",
                                new Font(Font.HELVETICA, 9, Font.BOLD, ACCENT));
                thankYou.setAlignment(Element.ALIGN_CENTER);
                thankYou.setSpacingBefore(15);
                document.add(thankYou);

                document.close();
                return out.toByteArray();
        }

        public String saveInvoiceAsPdf(Bill bill) throws Exception {
                // Ensure directory exists
                File directory = new File(INVOICE_DIR);
                if (!directory.exists()) {
                        directory.mkdirs();
                }

                byte[] pdfData = generateInvoice(bill);
                String filename = bill.getInvoiceNumber() != null
                                ? bill.getInvoiceNumber() + ".pdf"
                                : "invoice-" + bill.getId() + ".pdf";

                String filePath = INVOICE_DIR + filename;

                try (FileOutputStream fos = new FileOutputStream(filePath)) {
                        fos.write(pdfData);
                }

                return filePath;
        }

        public byte[] getInvoiceFromDisk(String filename) throws Exception {
                String filePath = INVOICE_DIR + filename;
                File file = new File(filePath);
                if (file.exists()) {
                        return Files.readAllBytes(Paths.get(filePath));
                }
                return null;
        }

        public boolean existsOnDisk(String filename) {
                return new File(INVOICE_DIR + filename).exists();
        }

        // ==================== HELPER METHODS ====================

        private Paragraph createLabelValue(String label, String value, Font labelFont, Font valueFont) {
                Paragraph p = new Paragraph();
                p.add(new Chunk(label + " ", labelFont));
                p.add(new Chunk(value, valueFont));
                p.setSpacingAfter(2);
                return p;
        }

        private void addTableCell(PdfPTable table, String content, Font font, int alignment, Color bgColor) {
                PdfPCell cell = new PdfPCell(new Phrase(content, font));
                cell.setHorizontalAlignment(alignment);
                cell.setPadding(4);
                cell.setBackgroundColor(bgColor);
                cell.setBorderColor(BORDER_COLOR);
                cell.setBorderWidth(0.5f);
                table.addCell(cell);
        }

        private void addSummaryRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont,
                        Color bg) {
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

        private String formatCurrency(BigDecimal value) {
                if (value == null)
                        return "0.00";
                return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
        }
}
