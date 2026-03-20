package com.jewellery.config;

import com.jewellery.model.*;
import com.jewellery.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
public class DummyDataSeeder {

    @Bean
    CommandLineRunner seedDummyData(
            CustomerRepository customerRepo,
            VendorRepository vendorRepo,
            ProductRepository productRepo,
            InventoryRepository inventoryRepo,
            PurchaseRepository purchaseRepo,
            BillRepository billRepo,
            GoldRateRepository goldRateRepo,
            CategoryRepository categoryRepo) {
        return args -> {
            if (customerRepo.count() > 0) {
                System.out.println("Dummy data already exists. Skipping dummy seeder.");
                return;
            }
            System.out.println("--- SEEDING DUMMY DATA ---");

            // 0. Categories
            for (String catName : Arrays.asList("Necklace", "Ring", "Bangle", "Earring", "Chain", "Pendant", "Bracelet",
                    "Anklet")) {
                Category cat = new Category();
                cat.setName(catName);
                cat.setActive(true);
                categoryRepo.save(cat);
            }

            // 1. Gold Rate
            GoldRate rate = new GoldRate();
            rate.getRate24K();
            rate.getRate24K();
            rate.getRate24K();
            rate.setDate(LocalDate.now());
            goldRateRepo.save(rate);

            // 2. Customers
            Customer c1 = new Customer();
            c1.setName("Rahul Sharma");
            c1.setPhone("9876543210");
            c1.setCity("Mumbai");
            Customer c2 = new Customer();
            c2.setName("Priya Singh");
            c2.setPhone("8765432109");
            c2.setCity("Delhi");
            Customer c3 = new Customer();
            c3.setName("Amit Patel");
            c3.setPhone("7654321098");
            c3.setCity("Ahmedabad");
            Customer c4 = new Customer();
            c4.setName("Sneha Reddy");
            c4.setPhone("6543210987");
            c4.setCity("Hyderabad");
            Customer c5 = new Customer();
            c5.setName("Vikram Verma");
            c5.setPhone("5432109876");
            c5.setCity("Bangalore");
            customerRepo.saveAll(Arrays.asList(c1, c2, c3, c4, c5));

            // 3. Vendors
            Vendor v1 = new Vendor();
            v1.setVendorName("Gold Star Jewellers");
            v1.setPhone("9998887770");
            v1.setPricingType("DAILY_RATE");
            Vendor v2 = new Vendor();
            v2.setVendorName("Diamond Palace");
            v2.setPhone("8887776660");
            v2.setPricingType("FIXED");
            Vendor v3 = new Vendor();
            v3.setVendorName("Kalyan Wholesale");
            v3.setPhone("7776665550");
            v3.setPricingType("TOUCH");
            vendorRepo.saveAll(Arrays.asList(v1, v2, v3));

            // 4. Products
            Product p1 = new Product();
            p1.setProductName("Gold Necklace");
            p1.setProductCode("GN-001");
            p1.setCategory("Necklace");
            p1.setWeight(25.5);
            p1.setPurity(22);
            p1.setMakingCharges(500);
            p1.setStockQty(5);
            Product p2 = new Product();
            p2.setProductName("Diamond Ring");
            p2.setProductCode("DR-002");
            p2.setCategory("Ring");
            p2.setWeight(4.2);
            p2.setPurity(18);
            p2.setMakingCharges(1500);
            p2.setStockQty(10);
            Product p3 = new Product();
            p3.setProductName("Gold Bangle");
            p3.setProductCode("GB-003");
            p3.setCategory("Bangle");
            p3.setWeight(15.0);
            p3.setPurity(22);
            p3.setMakingCharges(300);
            p3.setStockQty(8);
            Product p4 = new Product();
            p4.setProductName("Silver Anklet");
            p4.setProductCode("SA-004");
            p4.setCategory("Anklet");
            p4.setWeight(50.0);
            p4.setPurity(99.9);
            p4.setMakingCharges(50);
            p4.setStockQty(20);
            Product p5 = new Product();
            p5.setProductName("Gold Chain");
            p5.setProductCode("GC-005");
            p5.setCategory("Chain");
            p5.setWeight(12.5);
            p5.setPurity(24);
            p5.setMakingCharges(200);
            p5.setStockQty(15);
            productRepo.saveAll(Arrays.asList(p1, p2, p3, p4, p5));

            // 5. Inventory
            Inventory i1 = new Inventory();
            i1.setProductId(p1.getId());
            i1.setVendorId(v1.getId());
            i1.setStatus(Inventory.InventoryStatus.OWNED);
            i1.setPurchaseValue(new BigDecimal("150000"));
            Inventory i2 = new Inventory();
            i2.setProductId(p2.getId());
            i2.setVendorId(v2.getId());
            i2.setStatus(Inventory.InventoryStatus.SOLD);
            i2.setPurchaseValue(new BigDecimal("45000"));
            Inventory i3 = new Inventory();
            i3.setProductId(p3.getId());
            i3.setVendorId(v3.getId());
            i3.setStatus(Inventory.InventoryStatus.OWNED);
            i3.setPurchaseValue(new BigDecimal("90000"));
            Inventory i4 = new Inventory();
            i4.setProductId(p4.getId());
            i4.setVendorId(v1.getId());
            i4.setStatus(Inventory.InventoryStatus.SOLD);
            i4.setPurchaseValue(new BigDecimal("4000"));
            Inventory i5 = new Inventory();
            i5.setProductId(p5.getId());
            i5.setVendorId(v2.getId());
            i5.setStatus(Inventory.InventoryStatus.OWNED);
            i5.setPurchaseValue(new BigDecimal("85000"));
            Inventory i6 = new Inventory();
            i6.setProductId(p1.getId());
            i6.setVendorId(v1.getId());
            i6.setStatus(Inventory.InventoryStatus.SOLD);
            i6.setPurchaseValue(new BigDecimal("150000"));
            inventoryRepo.saveAll(Arrays.asList(i1, i2, i3, i4, i5, i6));

            // 6. Purchases
            Purchase pur1 = new Purchase();
            pur1.setVendorId(v1.getId());
            pur1.setPurchaseType(PurchaseType.DIRECT);
            pur1.setReferenceNumber("PUR-1001");
            pur1.setPurchaseDate(LocalDate.now().minusDays(10));
            pur1.setProductIds(Arrays.asList(p1.getId(), p4.getId()));
            pur1.setGoldRate(new BigDecimal("6800.00"));
            pur1.setNetGoldWeight(75.5);
            pur1.setFinalAmount(new BigDecimal("154000"));
            pur1.setStatus(PurchaseStatus.COMPLETED);

            Purchase pur2 = new Purchase();
            pur2.setVendorId(v2.getId());
            pur2.setPurchaseType(PurchaseType.DIRECT);
            pur2.setReferenceNumber("PUR-1002");
            pur2.setPurchaseDate(LocalDate.now().minusDays(5));
            pur2.setProductIds(Arrays.asList(p2.getId(), p5.getId()));
            pur2.setGoldRate(new BigDecimal("5600.00"));
            pur2.setNetGoldWeight(16.7);
            pur2.setFinalAmount(new BigDecimal("130000"));
            pur2.setStatus(PurchaseStatus.COMPLETED);
            purchaseRepo.saveAll(Arrays.asList(pur1, pur2));

            // 7. Bills
            BillItem bi1 = new BillItem();
            bi1.setInventoryId(i2.getId());
            bi1.setProductId(p2.getId());
            bi1.setProductName(p2.getProductName());
            bi1.setWeight(p2.getWeight());
            bi1.setPurity(p2.getPurity());
            bi1.setGoldRateUsed(new BigDecimal("5700"));
            bi1.setGoldValue(new BigDecimal("23940"));
            bi1.setMakingCharges(new BigDecimal("1500"));
            bi1.setItemTotal(new BigDecimal("25440"));
            bi1.setWastagePercent(0);
            bi1.setWastageValue(new BigDecimal("0"));
            bi1.setItemDiscount(new BigDecimal("0"));

            Bill b1 = new Bill();
            b1.setInvoiceNumber("INV-20231015-0001");
            b1.setCustomerId(c1.getId());
            b1.setItems(Arrays.asList(bi1));
            b1.setInventoryIds(Arrays.asList(i2.getId()));
            b1.setGoldRate(new BigDecimal("6900"));
            b1.setSubtotal(new BigDecimal("25440"));
            b1.setInvoiceDiscount(new BigDecimal("440"));
            b1.setTaxableAmount(new BigDecimal("25000"));
            b1.setGstAmount(new BigDecimal("750"));
            b1.setCgstAmount(new BigDecimal("375"));
            b1.setSgstAmount(new BigDecimal("375"));
            b1.setTotalAmount(new BigDecimal("25750"));
            b1.setBillDate(LocalDateTime.now().minusDays(8));

            BillItem bi2 = new BillItem();
            bi2.setInventoryId(i4.getId());
            bi2.setProductId(p4.getId());
            bi2.setProductName(p4.getProductName());
            bi2.setWeight(p4.getWeight());
            bi2.setPurity(p4.getPurity());
            bi2.setGoldRateUsed(new BigDecimal("80"));
            bi2.setGoldValue(new BigDecimal("4000"));
            bi2.setMakingCharges(new BigDecimal("500"));
            bi2.setItemTotal(new BigDecimal("4500"));
            bi2.setWastagePercent(0);
            bi2.setWastageValue(new BigDecimal("0"));
            bi2.setItemDiscount(new BigDecimal("0"));

            BillItem bi3 = new BillItem();
            bi3.setInventoryId(i6.getId());
            bi3.setProductId(p1.getId());
            bi3.setProductName(p1.getProductName());
            bi3.setWeight(p1.getWeight());
            bi3.setPurity(p1.getPurity());
            bi3.setGoldRateUsed(new BigDecimal("6900"));
            bi3.setGoldValue(new BigDecimal("175950"));
            bi3.setMakingCharges(new BigDecimal("5000"));
            bi3.setItemTotal(new BigDecimal("180950"));
            bi3.setWastagePercent(0);
            bi3.setWastageValue(new BigDecimal("0"));
            bi3.setItemDiscount(new BigDecimal("0"));

            Bill b2 = new Bill();
            b2.setInvoiceNumber("INV-20231020-0002");
            b2.setCustomerId(c2.getId());
            b2.setItems(Arrays.asList(bi2, bi3));
            b2.setInventoryIds(Arrays.asList(i4.getId(), i6.getId()));
            b2.setGoldRate(new BigDecimal("6900"));
            b2.setSubtotal(new BigDecimal("185450"));
            b2.setInvoiceDiscount(new BigDecimal("450"));
            b2.setTaxableAmount(new BigDecimal("185000"));
            b2.setGstAmount(new BigDecimal("5550"));
            b2.setCgstAmount(new BigDecimal("2775"));
            b2.setSgstAmount(new BigDecimal("2775"));
            b2.setTotalAmount(new BigDecimal("190550"));
            b2.setBillDate(LocalDateTime.now().minusDays(2));

            Bill b3 = new Bill();
            b3.setInvoiceNumber("INV-20231025-0003");
            b3.setCustomerId(c3.getId());
            b3.setItems(Arrays.asList(bi1));
            b3.setInventoryIds(Arrays.asList(i2.getId()));
            b3.setGoldRate(new BigDecimal("6900"));
            b3.setSubtotal(new BigDecimal("25440"));
            b3.setInvoiceDiscount(new BigDecimal("440"));
            b3.setTaxableAmount(new BigDecimal("25000"));
            b3.setGstAmount(new BigDecimal("750"));
            b3.setCgstAmount(new BigDecimal("375"));
            b3.setSgstAmount(new BigDecimal("375"));
            b3.setTotalAmount(new BigDecimal("25750"));
            b3.setBillDate(LocalDateTime.now().minusDays(15));

            Bill b4 = new Bill();
            b4.setInvoiceNumber("INV-20231026-0004");
            b4.setCustomerId(c4.getId());
            b4.setItems(Arrays.asList(bi2));
            b4.setInventoryIds(Arrays.asList(i4.getId()));
            b4.setGoldRate(new BigDecimal("6900"));
            b4.setSubtotal(new BigDecimal("4500"));
            b4.setInvoiceDiscount(new BigDecimal("0"));
            b4.setTaxableAmount(new BigDecimal("4500"));
            b4.setGstAmount(new BigDecimal("135"));
            b4.setCgstAmount(new BigDecimal("67.5"));
            b4.setSgstAmount(new BigDecimal("67.5"));
            b4.setTotalAmount(new BigDecimal("4635"));
            b4.setBillDate(LocalDateTime.now().minusDays(20));

            Bill b5 = new Bill();
            b5.setInvoiceNumber("INV-20231027-0005");
            b5.setCustomerId(c5.getId());
            b5.setItems(Arrays.asList(bi3));
            b5.setInventoryIds(Arrays.asList(i6.getId()));
            b5.setGoldRate(new BigDecimal("6900"));
            b5.setSubtotal(new BigDecimal("180950"));
            b5.setInvoiceDiscount(new BigDecimal("950"));
            b5.setTaxableAmount(new BigDecimal("180000"));
            b5.setGstAmount(new BigDecimal("5400"));
            b5.setCgstAmount(new BigDecimal("2700"));
            b5.setSgstAmount(new BigDecimal("2700"));
            b5.setTotalAmount(new BigDecimal("185400"));
            b5.setBillDate(LocalDateTime.now().minusDays(30));

            billRepo.saveAll(Arrays.asList(b1, b2, b3, b4, b5));

            System.out.println("--- DUMMY DATA SEEDING COMPLETE ---");
        };
    }
}
