package com.jewellery.repository;

import com.jewellery.model.GoldRate;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GoldRateRepository extends MongoRepository<GoldRate, String> {
    Optional<GoldRate> findByDate(LocalDate date);

    List<GoldRate> findByDateBetweenOrderByDateAsc(LocalDate startDate, LocalDate endDate);
}
