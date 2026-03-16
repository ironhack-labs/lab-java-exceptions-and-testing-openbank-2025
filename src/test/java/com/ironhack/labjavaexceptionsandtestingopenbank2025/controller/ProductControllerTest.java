package com.ironhack.labjavaexceptionsandtestingopenbank2025.controller;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.exception.InvalidPriceRangeException;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.exception.ProductNotFoundException;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private static final String VALID_KEY = "123456";
    private static final String INVALID_KEY = "wrong";

    private ProductResponse createTestProduct(Long id, String name, double price, String category, int quantity) {
        return new ProductResponse(id, name, price, category, quantity);
    }

    @Test
    void getAll_validKey_returnsOk() throws Exception {
        ProductSummary s1 = new ProductSummary(1L, "Baku Tea");
        ProductSummary s2 = new ProductSummary(2L, "Ganja Carpet");

        when(productService.findAll()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Baku Tea"))
                .andExpect(jsonPath("$[1].name").value("Ganja Carpet"));
    }

    @Test
    void getAll_invalidKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/products")
                        .header("API-Key", INVALID_KEY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getAll_missingKey_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAll_byName_returnsOk() throws Exception {
        ProductResponse product = createTestProduct(1L, "Baku Tea", 5.0, "Food", 100);

        when(productService.findByName("Baku Tea")).thenReturn(product);

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY)
                        .param("name", "Baku Tea"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Baku Tea"));
    }

    @Test
    void getAll_byName_notFound_returns404() throws Exception {
        when(productService.findByName("Not Existing Product"))
                .thenThrow(new ProductNotFoundException("Product not found"));

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY)
                        .param("name", "Not Existing Product"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAll_byCategory_returnsOk() throws Exception {
        ProductSummary s1 = new ProductSummary(1L, "Baku Tea");

        when(productService.findByCategory("Food")).thenReturn(List.of(s1));

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY)
                        .param("category", "Food"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Baku Tea"));
    }

    @Test
    void getAll_byPriceRange_validRange_returnsOk() throws Exception {
        ProductSummary s1 = new ProductSummary(1L, "Baku Tea");

        when(productService.findByPriceRange(1.0, 20.0)).thenReturn(List.of(s1));

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY)
                        .param("min", "1")
                        .param("max", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Baku Tea"));
    }

    @Test
    void getAll_byPriceRange_invalidRange_returnsBadRequest() throws Exception {
        when(productService.findByPriceRange(1000.0, 10.0))
                .thenThrow(new InvalidPriceRangeException("Lower price cannot be greater than upper price"));

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_KEY)
                        .param("min", "1000")
                        .param("max", "10"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getById_validId_returnsOk() throws Exception {
        ProductResponse product = createTestProduct(1L, "Baku Tea", 5.0, "Food", 100);

        when(productService.findById(1L)).thenReturn(product);

        mockMvc.perform(get("/products/1")
                        .header("API-Key", VALID_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Baku Tea"));
    }

    @Test
    void getById_invalidId_returns404() throws Exception {
        when(productService.findById(999L))
                .thenThrow(new ProductNotFoundException("Product not found with id: 999"));

        mockMvc.perform(get("/products/999")
                        .header("API-Key", VALID_KEY))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        ProductResponse created = createTestProduct(4L, "Nakhchivan Pomegranate", 8.0, "Food", 50);

        when(productService.create(any(CreateProductRequest.class))).thenReturn(created);

        mockMvc.perform(post("/products")
                        .header("API-Key", VALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Nakhchivan Pomegranate",
                                  "category": "Food",
                                  "price": 8.0,
                                  "quantity": 50
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nakhchivan Pomegranate"))
                .andExpect(jsonPath("$.price").value(8.0));
    }

    @Test
    void create_negativePrice_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/products")
                        .header("API-Key", VALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Nakhchivan Pomegranate",
                                  "category": "Food",
                                  "price": -5.0,
                                  "quantity": 50
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_shortName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/products")
                        .header("API-Key", VALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "AZ",
                                  "category": "Food",
                                  "price": 8.0,
                                  "quantity": 50
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_invalidKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(post("/products")
                        .header("API-Key", INVALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Nakhchivan Pomegranate",
                                  "category": "Food",
                                  "price": 8.0,
                                  "quantity": 50
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void update_validBody_returnsOk() throws Exception {
        ProductResponse updated = createTestProduct(1L, "Sheki Halva", 12.0, "Food", 30);

        when(productService.update(eq(1L), any(UpdateProductRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/products/1")
                        .header("API-Key", VALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Sheki Halva",
                                  "category": "Food",
                                  "price": 12.0,
                                  "quantity": 30
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Sheki Halva"))
                .andExpect(jsonPath("$.price").value(12.0));
    }

    @Test
    void update_invalidId_returns404() throws Exception {
        when(productService.update(eq(999L), any(UpdateProductRequest.class)))
                .thenThrow(new ProductNotFoundException("Product not found with id: 999"));

        mockMvc.perform(put("/products/999")
                        .header("API-Key", VALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Sheki Halva",
                                  "category": "Food",
                                  "price": 12.0,
                                  "quantity": 30
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_validId_returns204() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/products/1")
                        .header("API-Key", VALID_KEY))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_invalidId_returns404() throws Exception {
        doThrow(new ProductNotFoundException("Product not found with id: 999"))
                .when(productService).delete(999L);

        mockMvc.perform(delete("/products/999")
                        .header("API-Key", VALID_KEY))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_invalidKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/products/1")
                        .header("API-Key", INVALID_KEY))
                .andExpect(status().isUnauthorized());
    }
}