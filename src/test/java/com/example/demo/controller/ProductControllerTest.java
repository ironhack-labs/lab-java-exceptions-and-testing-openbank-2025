package com.example.demo.controller;

import com.example.demo.dto.ProductDTO;
import com.example.demo.mapper.ProductMapper;
import com.example.demo.model.Product;
import com.example.demo.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private ProductMapper productMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String API_KEY = "123456";
    private static final String INVALID_KEY = "wrong";

    private ProductDTO sampleDTO;
    private Product sampleEntity;

    @BeforeEach
    void setUp() {
        sampleDTO = new ProductDTO("Laptop", 999.99, "Electronics", 10);
        sampleEntity = new Product("Laptop", 999.99, "Electronics", 10);

        // Default mapper stubs
        when(productMapper.toEntity(any(ProductDTO.class))).thenReturn(sampleEntity);
        when(productMapper.toDTO(any(Product.class))).thenReturn(sampleDTO);
    }

    // ─────────────────────────────────────────────
    // POST /products
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /products - 201 Created with valid data and valid API key")
    void addProduct_ValidRequest_Returns201() throws Exception {
        doNothing().when(productService).addProduct(any(Product.class));

        mockMvc.perform(post("/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Product added successfully!"));
    }

    @Test
    @DisplayName("POST /products - 401 Unauthorized when API key is missing")
    void addProduct_MissingApiKey_Returns401() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /products - 401 Unauthorized when API key is wrong")
    void addProduct_WrongApiKey_Returns401() throws Exception {
        mockMvc.perform(post("/products")
                        .header("API-Key", INVALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /products - 400 Bad Request when name is blank")
    void addProduct_BlankName_Returns400() throws Exception {
        ProductDTO invalid = new ProductDTO("", 10.0, "Cat", 1);

        mockMvc.perform(post("/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").exists());
    }

    @Test
    @DisplayName("POST /products - 400 Bad Request when name is too short")
    void addProduct_NameTooShort_Returns400() throws Exception {
        ProductDTO invalid = new ProductDTO("AB", 10.0, "Cat", 1);

        mockMvc.perform(post("/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name must be at least 3 characters long"));
    }

    @Test
    @DisplayName("POST /products - 400 Bad Request when price is negative")
    void addProduct_NegativePrice_Returns400() throws Exception {
        ProductDTO invalid = new ProductDTO("Laptop", -5.0, "Electronics", 1);

        mockMvc.perform(post("/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.price").value("Price must be a positive number"));
    }

    @Test
    @DisplayName("POST /products - 400 Bad Request when quantity is zero")
    void addProduct_ZeroQuantity_Returns400() throws Exception {
        ProductDTO invalid = new ProductDTO("Laptop", 10.0, "Electronics", 0);

        mockMvc.perform(post("/products")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.quantity").value("Quantity must be greater than zero"));
    }

    // ─────────────────────────────────────────────
    // GET /products
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /products - 200 OK returns list of products")
    void getAllProducts_ValidKey_Returns200() throws Exception {
        when(productService.getAllProducts()).thenReturn(Arrays.asList(sampleEntity));

        mockMvc.perform(get("/products")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"));
    }

    @Test
    @DisplayName("GET /products - 200 OK returns empty list when no products")
    void getAllProducts_Empty_Returns200() throws Exception {
        when(productService.getAllProducts()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /products - 401 Unauthorized when API key is missing")
    void getAllProducts_MissingKey_Returns401() throws Exception {
        mockMvc.perform(get("/products"))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // GET /products/{name}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /products/{name} - 200 OK when product exists")
    void getProductByName_Exists_Returns200() throws Exception {
        when(productService.getProductByName("Laptop")).thenReturn(sampleEntity);

        mockMvc.perform(get("/products/Laptop")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(999.99));
    }

    @Test
    @DisplayName("GET /products/{name} - 404 Not Found when product does not exist")
    void getProductByName_NotFound_Returns404() throws Exception {
        when(productService.getProductByName("Ghost")).thenReturn(null);

        mockMvc.perform(get("/products/Ghost")
                        .header("API-Key", API_KEY))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product with name 'Ghost' not found"));
    }

    @Test
    @DisplayName("GET /products/{name} - 401 Unauthorized with wrong API key")
    void getProductByName_BadKey_Returns401() throws Exception {
        mockMvc.perform(get("/products/Laptop")
                        .header("API-Key", INVALID_KEY))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // PUT /products/{name}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("PUT /products/{name} - 200 OK when product exists and update is valid")
    void updateProduct_ValidRequest_Returns200() throws Exception {
        when(productService.updateProduct(eq("Laptop"), any(Product.class))).thenReturn(true);

        mockMvc.perform(put("/products/Laptop")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("Product successfully updated!"));
    }

    @Test
    @DisplayName("PUT /products/{name} - 404 Not Found when product does not exist")
    void updateProduct_NotFound_Returns404() throws Exception {
        when(productService.updateProduct(eq("Ghost"), any(Product.class))).thenReturn(false);

        mockMvc.perform(put("/products/Ghost")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product with name 'Ghost' not found"));
    }

    @Test
    @DisplayName("PUT /products/{name} - 400 Bad Request when body is invalid")
    void updateProduct_InvalidBody_Returns400() throws Exception {
        ProductDTO invalid = new ProductDTO("", -1.0, "", 0);

        mockMvc.perform(put("/products/Laptop")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /products/{name} - 401 Unauthorized with missing API key")
    void updateProduct_MissingKey_Returns401() throws Exception {
        mockMvc.perform(put("/products/Laptop")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // DELETE /products/{name}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /products/{name} - 200 OK when product exists")
    void deleteProduct_Exists_Returns200() throws Exception {
        when(productService.deleteProduct("Laptop")).thenReturn(true);

        mockMvc.perform(delete("/products/Laptop")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().string("Product successfully deleted!"));
    }

    @Test
    @DisplayName("DELETE /products/{name} - 404 Not Found when product does not exist")
    void deleteProduct_NotFound_Returns404() throws Exception {
        when(productService.deleteProduct("Ghost")).thenReturn(false);

        mockMvc.perform(delete("/products/Ghost")
                        .header("API-Key", API_KEY))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product with name 'Ghost' not found"));
    }

    @Test
    @DisplayName("DELETE /products/{name} - 401 Unauthorized with missing API key")
    void deleteProduct_MissingKey_Returns401() throws Exception {
        mockMvc.perform(delete("/products/Laptop"))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // GET /products/category/{category}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /products/category/{category} - 200 OK returns matching products")
    void getProductsByCategory_ReturnsMatching() throws Exception {
        when(productService.getProductsByCategory("Electronics")).thenReturn(Arrays.asList(sampleEntity));

        mockMvc.perform(get("/products/category/Electronics")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Electronics"));
    }

    @Test
    @DisplayName("GET /products/category/{category} - 200 OK returns empty list for unknown category")
    void getProductsByCategory_NoMatch_ReturnsEmpty() throws Exception {
        when(productService.getProductsByCategory("Unknown")).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products/category/Unknown")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /products/category/{category} - 401 Unauthorized with missing API key")
    void getProductsByCategory_MissingKey_Returns401() throws Exception {
        mockMvc.perform(get("/products/category/Electronics"))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // GET /products/price?min=X&max=Y
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /products/price - 200 OK returns products in price range")
    void getProductsByPriceRange_ValidRange_Returns200() throws Exception {
        when(productService.getProductsByPriceRange(500.0, 1500.0)).thenReturn(Arrays.asList(sampleEntity));

        mockMvc.perform(get("/products/price")
                        .header("API-Key", API_KEY)
                        .param("min", "500.0")
                        .param("max", "1500.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"));
    }

    @Test
    @DisplayName("GET /products/price - 400 Bad Request when min > max")
    void getProductsByPriceRange_InvalidRange_Returns400() throws Exception {
        mockMvc.perform(get("/products/price")
                        .header("API-Key", API_KEY)
                        .param("min", "1000.0")
                        .param("max", "500.0"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid price range: min cannot be greater than max"));
    }

    @Test
    @DisplayName("GET /products/price - 200 OK returns empty list when no products in range")
    void getProductsByPriceRange_NoResults_ReturnsEmpty() throws Exception {
        when(productService.getProductsByPriceRange(0.01, 1.0)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/products/price")
                        .header("API-Key", API_KEY)
                        .param("min", "0.01")
                        .param("max", "1.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /products/price - 401 Unauthorized with missing API key")
    void getProductsByPriceRange_MissingKey_Returns401() throws Exception {
        mockMvc.perform(get("/products/price")
                        .param("min", "100.0")
                        .param("max", "500.0"))
                .andExpect(status().isUnauthorized());
    }
}