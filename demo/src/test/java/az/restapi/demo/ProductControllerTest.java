package az.restapi.demo;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import az.restapi.demo.controllers.ProductController;
import az.restapi.demo.models.Product;
import az.restapi.demo.security.ApiKeyAuthorization;
import az.restapi.demo.services.ProductService;
import tools.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


import java.util.List;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ApiKeyAuthorization apiKeyAuthorization;

    @Autowired
    private ObjectMapper objectMapper;

    String apiKey = "valid-key";

    private static Product createProducts(String name, double price, String category, int quantity) {

        return new Product(name, price, category, quantity);

    }

    @Test
    void shouldCreateProduct() throws Exception {

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);

        Product product = createProducts("namee", 100L, "category", 11);
        doNothing().when(productService).addNewProduct(any(Product.class));

        mockMvc.perform(post("/products/new-product")
                .header("API-Key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnAllProducts() throws Exception {
        Product product = createProducts("namee", 100L, "category", 11);
        Product product1 = createProducts("name", 100L, "category", 11);

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        when(productService.getAllProducts()).thenReturn(List.of(product, product1));

        mockMvc.perform(get("/products//show-all")
                .header("API-Key", apiKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("namee"));
    }

    @Test
    void shouldReturnProductsByName() throws Exception {

        Product product = createProducts("namee", 100L, "category", 11);
        Product product1 = createProducts("name", 100L, "category", 11);
        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        when(productService.getProductsByName("Laptop")).thenReturn(List.of(product, product1));

        mockMvc.perform(get("/products/name")
                .header("API-Key", apiKey))
                .andExpect(status().isOk());
    }

    @Test
    void shouldUpdateQuantity() throws Exception {

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        doNothing().when(productService).updateQuantity(1, 10);

        mockMvc.perform(put("/products/1")
                .header("API-Key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content("10"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDeleteProduct() throws Exception {

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        doNothing().when(productService).deleteProduct(1);

        mockMvc.perform(delete("/products/1")
                .header("API-Key", apiKey))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnProductsByCategory() throws Exception {
        Product product1 = createProducts("namee", 100L, "category", 11);
        Product product = createProducts("name", 100L, "category", 11);

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        when(productService.getByCategory("Electronics")).thenReturn(List.of(product, product1));

        mockMvc.perform(get("/products/category/Electronics")
                .header("API-Key", apiKey))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturnProductsByPriceRange() throws Exception {
        Product product1 = createProducts("namee", 1100.0, "category", 11);
        Product product2 = createProducts("name", 1050.0, "category", 11);

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);
        when(productService.getByPriceRange(1000.0, 1500.0))
                .thenReturn(List.of(product1, product2));

        mockMvc.perform(get("/products/price")
                .header("API-Key", apiKey)
                .param("min", "1000")
                .param("max", "1500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("namee"))
                .andExpect(jsonPath("$[1].name").value("name"));
    }

    @Test
    void shouldReturnUnauthorizedWhenApiKeyInvalid() throws Exception {

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(false);

        mockMvc.perform(get("/products/show-all")
                .header("API-Key", apiKey))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {

        when(apiKeyAuthorization.isUnauthorized(apiKey)).thenReturn(true);

        doThrow(new RuntimeException("Product not found"))
                .when(productService).deleteProduct(999);

        mockMvc.perform(delete("/products/999")
                .header("API-Key", apiKey))
                .andExpect(status().isInternalServerError());
    }
}
