package com.jewellery.controller;

import com.jewellery.model.GoldRate;
import com.jewellery.service.GoldRateService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/gold-rate")
public class GoldRateController {

    private final GoldRateService goldRateService;

    public GoldRateController(GoldRateService goldRateService) {
        this.goldRateService = goldRateService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/today")
    public GoldRate addOrUpdateTodayRate(@RequestParam("rate24K") BigDecimal rate24K) {
        return goldRateService.addOrUpdateTodayRate(rate24K);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @GetMapping("/today")
    public BigDecimal getTodayRate() {
        return goldRateService.getTodayRate24K();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @GetMapping("/history")
    public List<GoldRate> getLast7DaysRates() {
        return goldRateService.getLast7DaysRates();
    }
}
