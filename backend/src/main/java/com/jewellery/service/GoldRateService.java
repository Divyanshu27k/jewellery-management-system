package com.jewellery.service;

import com.jewellery.model.GoldRate;
import com.jewellery.repository.GoldRateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoldRateService {

    private final GoldRateRepository goldRateRepository;

    public GoldRateService(GoldRateRepository goldRateRepository) {
        this.goldRateRepository = goldRateRepository;
    }

    // Add or update today's 24K gold rate
    public GoldRate addOrUpdateTodayRate(BigDecimal rate24K) {

        LocalDate today = LocalDate.now();

        GoldRate goldRate = goldRateRepository
                .findByDate(today)
                .orElse(new GoldRate());

        goldRate.setDate(today);
        goldRate.setRate24K(rate24K);

        return goldRateRepository.save(goldRate);
    }

    // Get today's 24K gold rate
    public BigDecimal getTodayRate24K() {
        return goldRateRepository
                .findByDate(LocalDate.now())
                .map(GoldRate::getRate24K)
                .orElseGet(() -> {
                    List<GoldRate> lastRates = getLast7DaysRates();
                    if (!lastRates.isEmpty()) {
                        return lastRates.get(lastRates.size() - 1).getRate24K();
                    }
                    return BigDecimal.ZERO;
                });
    }

    // Get last 7 gold rate entries (most recent)
    public List<GoldRate> getLast7DaysRates() {
        List<GoldRate> allRates = goldRateRepository.findAll();
        // Sort by date descending, take last 7, reverse to ascending
        return allRates.stream()
                .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
                .limit(7)
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .collect(Collectors.toList());
    }
}
