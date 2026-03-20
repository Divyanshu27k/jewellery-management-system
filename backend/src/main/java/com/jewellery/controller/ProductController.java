package com.jewellery.controller;

import com.jewellery.model.Category;
import com.jewellery.model.Product;
import com.jewellery.repository.CategoryRepository;
import com.jewellery.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductService productService, CategoryRepository categoryRepository) {
        this.productService = productService;
        this.categoryRepository = categoryRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<Product> saveProduct(@RequestBody Product product) {
        Product savedProduct = productService.saveProduct(product);
        return ResponseEntity.ok(savedProduct);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") String id, @RequestBody Product product) {
        return productService.getProductById(id)
                .map(existingProduct -> {
                    product.setId(id); // Ensure ID matches path
                    return ResponseEntity.ok(productService.saveProduct(product));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") String id) {
        return productService.getProductById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deactivateProduct(@PathVariable("id") String id) {

        return productService.getProductById(id)
                .map(product -> {
                    product.setActive(false);
                    productService.saveProduct(product);
                    return ResponseEntity.ok("Product deactivated successfully");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ── Category Endpoints (inside Product module) ──────────────────

    @PreAuthorize("hasAnyRole('ADMIN','STAFF')")
    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryRepository.findByActiveTrue());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/categories")
    public ResponseEntity<?> createCategory(@RequestBody Category category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Category name is required");
        }
        // Check for duplicates
        if (categoryRepository.findByName(category.getName().trim()).isPresent()) {
            return ResponseEntity.badRequest().body("Category already exists");
        }
        category.setName(category.getName().trim());
        category.setActive(true);
        return ResponseEntity.ok(categoryRepository.save(category));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable("id") String id) {
        return categoryRepository.findById(id)
                .map(cat -> {
                    cat.setActive(false);
                    categoryRepository.save(cat);
                    return ResponseEntity.ok("Category deactivated");
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
