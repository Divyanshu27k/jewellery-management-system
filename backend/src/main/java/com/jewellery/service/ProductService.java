package com.jewellery.service;

import com.jewellery.model.Product;
import com.jewellery.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product saveProduct(Product product) {
        if (product.getId() == null) {
            product.setStockQty(0);
        } else {
            productRepository.findById(product.getId()).ifPresent(existing -> {
                product.setStockQty(existing.getStockQty());
            });
        }
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        return productRepository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public Optional<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    public void deleteProduct(String id) {
        productRepository.deleteById(id);
    }
}
