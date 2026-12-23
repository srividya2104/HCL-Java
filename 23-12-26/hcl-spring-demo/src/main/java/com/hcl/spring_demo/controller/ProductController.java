package com.hcl.spring_demo.controller;

import com.hcl.spring_demo.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/products")
public class ProductController {

    // Temporary in-memory storage. Data is cleared when the application restarts.
    private final List<Product> products = new ArrayList<>();

    // CREATE: POST /products
    @PostMapping
    public ResponseEntity<Product> addProduct(@RequestBody Product product) {
        Optional<Product> duplicate = products.stream()
                .filter(existing -> existing.getId() == product.getId())
                .findFirst();

        if (duplicate.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        products.add(product);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    // READ ALL: GET /products
    @GetMapping
    public List<Product> getAllProducts() {
        return products;
    }

    // READ ONE: GET /products/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable int id) {
        return products.stream()
                .filter(product -> product.getId() == id)
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // UPDATE: PUT /products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable int id,
            @RequestBody Product updatedProduct) {

        for (Product product : products) {
            if (product.getId() == id) {
                product.setName(updatedProduct.getName());
                product.setPrice(updatedProduct.getPrice());
                product.setQuantity(updatedProduct.getQuantity());
                return ResponseEntity.ok(product);
            }
        }

        return ResponseEntity.notFound().build();
    }

    // DELETE: DELETE /products/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable int id) {
        boolean removed = products.removeIf(product -> product.getId() == id);

        if (removed) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
