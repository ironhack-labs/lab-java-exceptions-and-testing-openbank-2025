package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST Controller for managing Product resources.
 * Accepts and returns ProductDTO objects; maps to/from Product entities internally.
 * All endpoints require a valid API-Key header for authentication.
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private static final String AUTH_KEY = "123456";

    public ProductController(ProductService productService, ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }

    private boolean isUnauthorized(String apiKey) {
        return apiKey == null || !apiKey.equals(AUTH_KEY);
    }

    /**
     * POST /products — Adds a new product.
     */
    @PostMapping
    public ResponseEntity<String> addProduct(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @Valid @RequestBody ProductDTO productDTO) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        productService.addProduct(productMapper.toEntity(productDTO));
        return ResponseEntity.status(HttpStatus.CREATED).body("Product added successfully!");
    }

    /**
     * GET /products — Retrieves all products as DTOs.
     */
    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestHeader(value = "API-Key", required = false) String apiKey) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        List<ProductDTO> dtos = productService.getAllProducts().stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /products/{name} — Retrieves a product by name.
     */
    @GetMapping("/{name}")
    public ResponseEntity<?> getProductByName(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String name) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        Product product = productService.getProductByName(name);
        if (product == null) {
            throw new ResourceNotFoundException("Product with name '" + name + "' not found");
        }
        return ResponseEntity.ok(productMapper.toDTO(product));
    }

    /**
     * PUT /products/{name} — Updates a product by name.
     */
    @PutMapping("/{name}")
    public ResponseEntity<String> updateProduct(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String name,
            @Valid @RequestBody ProductDTO updatedDTO) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        boolean updated = productService.updateProduct(name, productMapper.toEntity(updatedDTO));
        if (!updated) {
            throw new ResourceNotFoundException("Product with name '" + name + "' not found");
        }
        return ResponseEntity.ok("Product successfully updated!");
    }

    /**
     * DELETE /products/{name} — Deletes a product by name.
     */
    @DeleteMapping("/{name}")
    public ResponseEntity<String> deleteProduct(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String name) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing API key");
        }
        boolean deleted = productService.deleteProduct(name);
        if (!deleted) {
            throw new ResourceNotFoundException("Product with name '" + name + "' not found");
        }
        return ResponseEntity.ok("Product successfully deleted!");
    }

    /**
     * GET /products/category/{category} — Retrieves products by category.
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ProductDTO>> getProductsByCategory(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @PathVariable String category) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        List<ProductDTO> dtos = productService.getProductsByCategory(category).stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /products/price?min=X&max=Y — Retrieves products within a price range.
     */
    @GetMapping("/price")
    public ResponseEntity<List<ProductDTO>> getProductsByPriceRange(
            @RequestHeader(value = "API-Key", required = false) String apiKey,
            @RequestParam double min,
            @RequestParam double max) {

        if (isUnauthorized(apiKey)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
        if (min > max) {
            throw new IllegalArgumentException("Invalid price range: min cannot be greater than max");
        }
        List<ProductDTO> dtos = productService.getProductsByPriceRange(min, max).stream()
                .map(productMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
}