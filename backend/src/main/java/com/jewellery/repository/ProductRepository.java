package com.jewellery.repository;

import com.jewellery.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends MongoRepository<Product, String> {

    java.util.List<Product> findByStockQtyLessThan(int stockQty);

    java.util.List<Product> findByActiveTrue();

    java.util.List<Product> findByActiveTrueOrderByCreatedAtDesc();
}
