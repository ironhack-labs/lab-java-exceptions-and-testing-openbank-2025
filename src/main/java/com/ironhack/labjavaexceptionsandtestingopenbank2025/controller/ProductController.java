package com.ironhack.labjavaexceptionsandtestingopenbank2025.controller;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.exception.InvalidApiKeyException;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private static final String API_KEY = "123456";
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    private void validateApiKey(String apiKey) {
        if (!API_KEY.equals(apiKey)) {
            throw new InvalidApiKeyException("Invalid API Key");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestHeader("API-Key") String apiKey,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double min,
            @RequestParam(required = false) Double max) {
        validateApiKey(apiKey);
        if (name != null) return ResponseEntity.ok(productService.findByName(name));
        if (category != null) return ResponseEntity.ok(productService.findByCategory(category));
        if (min != null && max != null) return ResponseEntity.ok(productService.findByPriceRange(min, max));
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(
            @RequestHeader("API-Key") String apiKey,
            @PathVariable Long id) {
        validateApiKey(apiKey);
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @RequestHeader("API-Key") String apiKey,
            @Valid @RequestBody CreateProductRequest request) {
        validateApiKey(apiKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @RequestHeader("API-Key") String apiKey,
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        validateApiKey(apiKey);
        return ResponseEntity.ok(productService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @RequestHeader("API-Key") String apiKey,
            @PathVariable Long id) {
        validateApiKey(apiKey);
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}