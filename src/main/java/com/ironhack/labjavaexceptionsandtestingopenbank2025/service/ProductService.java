package com.ironhack.labjavaexceptionsandtestingopenbank2025.service;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.exception.InvalidPriceRangeException;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.exception.ProductNotFoundException;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.mapper.ProductMapper;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.model.Product;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {

    private final Map<Long, Product> products = new HashMap<>();
    private Long nextId = 1L;

    public ProductService() {
        seed();
    }

    private void seed() {
        Product p1 = new Product(nextId++, "Product 1", 12.0, "Food", 5);
        Product p2 = new Product(nextId++, "Product 2", 20.0, "Electronics", 3);
        Product p3 = new Product(nextId++, "Product 3", 15.0, "Clothing", 10);
        products.put(p1.getId(), p1);
        products.put(p2.getId(), p2);
        products.put(p3.getId(), p3);
    }

    public void reset() {
        products.clear();
        nextId = 1L;
        seed();
    }

    public List<ProductSummary> findAll() {
        return ProductMapper.toSummary(products.values().stream().toList());
    }

    public ProductResponse create(CreateProductRequest request) {
        Product product = ProductMapper.toModel(request);
        product.setId(nextId++);
        products.put(product.getId(), product);
        return ProductMapper.toResponse(product);
    }

    public ProductResponse findById(Long id) {
        return ProductMapper.toResponse(getProductOrThrow(id));
    }

    public List<ProductSummary> findByCategory(String category) {
        return ProductMapper.toSummary(
                products.values().stream()
                        .filter(p -> p.getCategory().equalsIgnoreCase(category))
                        .toList()
        );
    }

    public List<ProductSummary> findByPriceRange(double lower, double upper) {
        if (lower > upper) {
            throw new InvalidPriceRangeException("Lower price cannot be greater than upper price");
        }
        return ProductMapper.toSummary(
                products.values().stream()
                        .filter(p -> p.getPrice() >= lower && p.getPrice() <= upper)
                        .toList()
        );
    }

    public ProductResponse findByName(String name) {
        Product product = products.values().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));
        return ProductMapper.toResponse(product);
    }

    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product existing = getProductOrThrow(id);
        if (request.getName() != null) existing.setName(request.getName());
        if (request.getPrice() > 0) existing.setPrice(request.getPrice());
        if (request.getCategory() != null) existing.setCategory(request.getCategory());
        if (request.getQuantity() > 0) existing.setQuantity(request.getQuantity());
        return ProductMapper.toResponse(existing);
    }

    public void delete(Long id) {
        getProductOrThrow(id);
        products.remove(id);
    }

    private Product getProductOrThrow(Long id) {
        Product product = products.get(id);
        if (product == null) {
            throw new ProductNotFoundException("Product not found with id: " + id);
        }
        return product;
    }
}