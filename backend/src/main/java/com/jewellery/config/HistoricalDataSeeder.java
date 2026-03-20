package com.jewellery.config;

import com.jewellery.model.Bill;
import com.jewellery.model.Purchase;
import com.jewellery.model.PurchaseStatus;
import com.jewellery.model.PurchaseType;
import com.jewellery.repository.BillRepository;
import com.jewellery.repository.PurchaseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Configuration
public class HistoricalDataSeeder {

    @Bean
    CommandLineRunner seedHistoricalData(BillRepository billRepo, PurchaseRepository purchaseRepo) {
        return args -> {
            // Only run if we don't have historical data already
            if (billRepo.findAll().stream()
                    .anyMatch(b -> b.getInvoiceNumber() != null && b.getInvoiceNumber().startsWith("INV-HIST-"))) {
                System.out.println("Historical data already exists in database. Skipping injection.");
                return;
            }
            System.out.println("--- SEEDING HISTORICAL DATA FOR CHARTS ---");

            // Generate bills for the past 6 months
            for (int i = 1; i <= 6; i++) {
                Bill b1 = new Bill();
                b1.setInvoiceNumber("INV-HIST-" + i + "-1");
                b1.setTotalAmount(new BigDecimal(150000 + (Math.random() * 50000))); // 1.5L to 2L
                b1.setBillDate(LocalDateTime.now().minusMonths(i).minusDays(5));

                Bill b2 = new Bill();
                b2.setInvoiceNumber("INV-HIST-" + i + "-2");
                b2.setTotalAmount(new BigDecimal(80000 + (Math.random() * 40000))); // 80k to 1.2L
                b2.setBillDate(LocalDateTime.now().minusMonths(i).minusDays(15));

                Bill b3 = new Bill();
                b3.setInvoiceNumber("INV-HIST-" + i + "-3");
                b3.setTotalAmount(new BigDecimal(250000 + (Math.random() * 100000))); // 2.5L to 3.5L
                b3.setBillDate(LocalDateTime.now().minusMonths(i).minusDays(25));

                billRepo.saveAll(Arrays.asList(b1, b2, b3));

                // Generate purchases for the past 6 months
                Purchase p1 = new Purchase();
                p1.setReferenceNumber("PUR-HIST-" + i + "-1");
                p1.setPurchaseType(PurchaseType.DIRECT);
                p1.setStatus(PurchaseStatus.COMPLETED);
                p1.setFinalAmount(new BigDecimal(100000 + (Math.random() * 50000)));
                p1.setPurchaseDate(LocalDate.now().minusMonths(i).minusDays(2));

                Purchase p2 = new Purchase();
                p2.setReferenceNumber("PUR-HIST-" + i + "-2");
                p2.setPurchaseType(PurchaseType.DIRECT);
                p2.setStatus(PurchaseStatus.COMPLETED);
                p2.setFinalAmount(new BigDecimal(200000 + (Math.random() * 80000)));
                p2.setPurchaseDate(LocalDate.now().minusMonths(i).minusDays(20));

                purchaseRepo.saveAll(Arrays.asList(p1, p2));
            }

            System.out.println("--- HISTORICAL DATA SEEDED SUCCESSFULLY ---");
        };
    }
}
