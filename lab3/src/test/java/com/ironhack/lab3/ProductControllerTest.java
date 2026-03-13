package com.ironhack.lab3;


import com.ironhack.lab3.controller.ProductController;
import com.ironhack.lab3.model.Product;
import com.ironhack.lab3.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private Product createTestProduct (String name, double price,String category,int quantity){
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setCategory(category);
        product.setQuantity(quantity);
        return product;
    }
    //Test
    @Test // GET /api/products
    void getProducts_returnsOk() throws Exception {

        // Arrange
        Product p1 = createTestProduct("Laptop",1200,"Electronics",5);
        Product p2 = createTestProduct("Phone",800,"Electronics",10);

        when(productService.findAll()).thenReturn(List.of(p1,p2));

        // Act & Assert
        mockMvc.perform(get("/api/products")
                        .header("API-Key","123456"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Phone"));
    }
    // POST /api/products
    @Test
    void createProduct_returnsOk() throws Exception {

        // Arrange
        Product product = createTestProduct("Keyboard",150,"Electronics",20);

        when(productService.create(product)).thenReturn(product);

        // Act & Assert
        mockMvc.perform(post("/api/products")
                        .header("API-Key","123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                        "name":"Keyboard",
                        "price":150,
                        "category":"Electronics",
                        "quantity":20
                        }
                        """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.price").value(150));
    }

    // Invalid API key
    @Test
    void getProducts_invalidApiKey_returnsError() throws Exception {

        mockMvc.perform(get("/api/products")
                        .header("API-Key","wrong"))
                .andDo(print())
                .andExpect(status().isInternalServerError());
    }
}
