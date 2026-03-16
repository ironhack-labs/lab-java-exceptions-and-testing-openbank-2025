package com.example.demo.ControllerTests;

import com.example.demo.Services.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    private final String VALID_API_KEY="SECRET";
    @Test
    public void testGetProduct_unauthorized() throws Exception{
        mockMvc.perform(get("/products/iPhone")
                        .header("API-Key","wrong-key"))
                .andExpect(status().isUnauthorized());
    }
    @Test
    public void testGetProduct_notFound() throws Exception{
        when(productService.getByName("Laptop")).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/Laptop")
                        .header("API-Key",VALID_API_KEY))
                .andExpect(status().isNotFound());
    }
    @Test
    public void testPriceRange_invalid() throws Exception{
        mockMvc.perform(get("/products/price")
                        .param("min","1000")
                        .param("max","500")
                        .header("API-Key",VALID_API_KEY))
                .andExpect(status().isBadRequest());
    }
}