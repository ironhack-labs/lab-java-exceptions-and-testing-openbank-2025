package com.ironhack.controller;

import com.ironhack.dto.request.ProductRequest;
import com.ironhack.dto.response.ProductResponse;
import com.ironhack.model.ProductCategory;
import com.ironhack.service.ProductService;
import com.ironhack.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {
    private static final String API_KEY = "123456";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductResponse createTestProduct(
            UUID id, String name, BigDecimal price, ProductCategory category, Integer quantity
    ) {
        return new ProductResponse(id, name, price, category, quantity);
    }

    @Test
    void anyEndpoint_withoutApiKey_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/v1/products"))
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createProduct_validRequest_returnsCreated() throws Exception {
        UUID id = UUID.randomUUID();
        ProductRequest request = new ProductRequest("Laptop", new BigDecimal("1200.50"), ProductCategory.ELECTRONICS, 10);
        ProductResponse response = createTestProduct(id, "Laptop", new BigDecimal("1200.50"), ProductCategory.ELECTRONICS, 10);

        when(productService.create(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1200.50))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void getProductById_existingId_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        ProductResponse response = createTestProduct(id, "Laptop", new BigDecimal("1200.50"), ProductCategory.ELECTRONICS, 10);

        when(productService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/v1/products/{id}", id)
                        .header("API-Key", API_KEY))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1200.50))
                .andExpect(jsonPath("$.category").value("ELECTRONICS"))
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void getProductById_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(productService.getById(id)).thenThrow(new NotFoundException("Product with id " + id + " not found"));

        mockMvc.perform(get("/v1/products/{id}", id)
                        .header("API-Key", API_KEY))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void getProducts_returnsList() throws Exception {
        ProductResponse p1 = createTestProduct(UUID.randomUUID(), "Laptop", new BigDecimal("1200.50"), ProductCategory.ELECTRONICS, 10);
        ProductResponse p2 = createTestProduct(UUID.randomUUID(), "Desk", new BigDecimal("250.00"), ProductCategory.FURNITURE, 5);

        when(productService.getProducts(null, null, null, null)).thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/v1/products")
                        .header("API-Key", API_KEY))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Desk"));
    }

    @Test
    void getProducts_withFilters_returnsFilteredList() throws Exception {
        ProductResponse p = createTestProduct(UUID.randomUUID(), "Laptop", new BigDecimal("1200.50"), ProductCategory.ELECTRONICS, 10);

        when(productService.getProducts("Laptop", ProductCategory.ELECTRONICS, new BigDecimal("1000"), new BigDecimal("1500")))
                .thenReturn(List.of(p));

        mockMvc.perform(get("/v1/products")
                        .header("API-Key", API_KEY)
                        .param("name", "Laptop")
                        .param("category", "ELECTRONICS")
                        .param("startPrice", "1000")
                        .param("endPrice", "1500"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[0].price").value(1200.50))
                .andExpect(jsonPath("$[0].category").value("ELECTRONICS"));
    }

    @Test
    void updateProduct_existingId_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();
        ProductRequest request = new ProductRequest("Laptop Updated", new BigDecimal("1300"), ProductCategory.ELECTRONICS, 8);
        ProductResponse response = createTestProduct(id, "Laptop Updated", new BigDecimal("1300"), ProductCategory.ELECTRONICS, 8);

        when(productService.update(eq(id), any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/products/{id}", id)
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop Updated"))
                .andExpect(jsonPath("$.price").value(1300))
                .andExpect(jsonPath("$.quantity").value(8));
    }

    @Test
    void updateProduct_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        ProductRequest request = new ProductRequest("Laptop", new BigDecimal("1200"), ProductCategory.ELECTRONICS, 10);

        when(productService.update(eq(id), any(ProductRequest.class)))
                .thenThrow(new NotFoundException("Product with id " + id + " not found"));

        mockMvc.perform(put("/v1/products/{id}", id)
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProduct_existingId_returnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(productService).delete(id);

        mockMvc.perform(delete("/v1/products/{id}", id)
                        .header("API-Key", API_KEY))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(productService).delete(id);
    }

    @Test
    void deleteProduct_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new NotFoundException("Product with id " + id + " not found")).when(productService).delete(id);

        mockMvc.perform(delete("/v1/products/{id}", id)
                        .header("API-Key", API_KEY))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
}