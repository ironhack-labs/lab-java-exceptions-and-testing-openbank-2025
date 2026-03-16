package com.ironhack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ironhack.models.Product;
import com.ironhack.services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestConstructor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ProductControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    public ProductControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @MockBean
    private ProductService productService;

    @Test
    void createProduct_ValidData_Returns201() throws Exception {
        Product mockProduct = new Product();
        mockProduct.setName("Laptop");
        mockProduct.setPrice(1200.00);

        when(productService.addProduct(any(Product.class))).thenReturn(mockProduct);

        mockMvc.perform(post("/products")
                        .header("API-Key", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(mockProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    void getProductByName_ProductExists_Returns200() throws Exception {
        Product mockProduct = new Product();
        mockProduct.setName("Monitor");

        when(productService.getProductByName("Monitor")).thenReturn(Optional.of(mockProduct));

        mockMvc.perform(get("/products/Monitor")
                        .header("API-Key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Monitor"));
    }

    @Test
    void getAllProducts_Returns200() throws Exception {
        Product p1 = new Product(); p1.setName("Mouse");
        Product p2 = new Product(); p2.setName("Keyboard");

        when(productService.getAllProducts()).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/products")
                        .header("API-Key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Mouse"));
    }

    @Test
    void updateProduct_ValidData_Returns200() throws Exception {
        Product updatedProduct = new Product();
        updatedProduct.setName("Laptop");
        updatedProduct.setPrice(1500.00); // New price

        when(productService.updateProduct(eq("Laptop"), any(Product.class))).thenReturn(updatedProduct);

        mockMvc.perform(put("/products/Laptop")
                        .header("API-Key", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedProduct)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(1500.00));
    }

    @Test
    void deleteProduct_ProductExists_Returns204() throws Exception {
        when(productService.deleteProduct("Tablet")).thenReturn(true);

        mockMvc.perform(delete("/products/Tablet")
                        .header("API-Key", "123456"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getProductsByCategory_Returns200() throws Exception {
        Product p = new Product();
        p.setName("Desk");
        p.setCategory("Furniture");

        when(productService.getProductsByCategory("Furniture")).thenReturn(List.of(p));

        mockMvc.perform(get("/products/category/Furniture")
                        .header("API-Key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Furniture"));
    }

    @Test
    void getProductByName_ProductDoesNotExist_Returns404() throws Exception {
        when(productService.getProductByName("GhostProduct")).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/GhostProduct")
                        .header("API-Key", "123456"))
                .andExpect(status().isNotFound()); // Or whatever status your GlobalExceptionHandler sets for "Product not found"
    }

    @Test
    void getProductsByPriceRange_InvalidRange_Returns400() throws Exception {
        mockMvc.perform(get("/products/price")
                        .header("API-Key", "123456")
                        .param("min", "500")
                        .param("max", "100")) // Min is greater than Max
                .andExpect(status().isBadRequest()); // Or whatever status your GlobalExceptionHandler sets for "Invalid price range"
    }

    @Test
    void anyRoute_MissingApiKey_ReturnsError() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isBadRequest()); // Or isUnauthorized(), depending on your exception handler
    }
}