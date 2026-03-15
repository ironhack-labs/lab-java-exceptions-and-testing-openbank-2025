package com.ironhack.labjavaspringbootrestapi.controller;

import com.ironhack.labjavaspringbootrestapi.model.Product;
import com.ironhack.labjavaspringbootrestapi.service.ProductService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class ProductControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private ProductService productService;

    private static final String VALID_API_KEY = "123456";

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();


        try {
            productService.create(new Product("Phone", "Electronics", 10, 800.0));
        } catch (Exception e) {}
    }

    @AfterEach
    void tearDown() {

        try { productService.delete("Phone"); } catch (Exception e) {}
        try { productService.delete("Tablet"); } catch (Exception e) {}
    }

    @Test
    void getAll_withValidKey_returnsOk() throws Exception {

        String expectedJson = "[{\"name\":\"Laptop\",\"category\":\"Electronics\",\"quantity\":10,\"price\":1500.0}," +
                "{\"name\":\"Phone\",\"category\":\"Electronics\",\"quantity\":10,\"price\":800.0}]";

        mockMvc.perform(get("/products")
                        .header("API-Key", VALID_API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void create_validRequest_returns201() throws Exception {
        String requestBody = """
                {
                    "name": "Tablet",
                    "price": 500.0,
                    "category": "Electronics",
                    "quantity": 5
                }
                """;

        String expectedJson = "{\"name\":\"Tablet\",\"category\":\"Electronics\",\"quantity\":5,\"price\":500.0}";

        mockMvc.perform(post("/products")
                        .header("API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void update_validRequest_returnsOk() throws Exception {
        String requestBody = """
                {
                    "name": "Updated Laptop",
                    "price": 1400.0,
                    "category": "Electronics",
                    "quantity": 3
                }
                """;

        String expectedJson = "{\"name\":\"Updated Laptop\",\"category\":\"Electronics\",\"quantity\":3,\"price\":1400.0}";

        mockMvc.perform(put("/products/Laptop")
                        .header("API-Key", VALID_API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void getByPriceRange_returnsList() throws Exception {
        String expectedJson = "[{\"name\":\"Phone\",\"category\":\"Electronics\",\"quantity\":10,\"price\":800.0}]";


        mockMvc.perform(get("/products/price")
                        .header("API-Key", VALID_API_KEY)
                        .param("min", "500.0")
                        .param("max", "1000.0"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void negativeCase_invalidRequest_returns400() throws Exception {

        mockMvc.perform(get("/products/price")
                        .header("API-Key", VALID_API_KEY)
                        .param("min", "invalid_type")
                        .param("max", "1000.0"))
                .andExpect(status().is(400))
                .andExpect(status().reason(containsString("Bad Request")));
    }
}