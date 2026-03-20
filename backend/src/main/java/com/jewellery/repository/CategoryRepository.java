package com.jewellery.repository;

import com.jewellery.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {
    List<Category> findByActiveTrue();

    Optional<Category> findByName(String name);
}
