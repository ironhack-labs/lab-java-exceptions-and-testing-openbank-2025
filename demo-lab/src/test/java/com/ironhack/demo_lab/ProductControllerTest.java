package com.ironhack.demo_lab;


import com.ironhack.demo_lab.controller.ProductController;
import com.ironhack.demo_lab.exception.ResourceNotFoundException;
import com.ironhack.demo_lab.models.Product;
import com.ironhack.demo_lab.services.ProductService;
import org.apache.catalina.LifecycleState;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.discovery.PackageSelector;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    private Product createTestProduct(Long id, String name, Double price, String category, Integer quantity){
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setQuantity(quantity);
        return product;
    }

    @Test
    void getAllBooks_validInput_returnsAll() throws Exception{
        Product p1 = createTestProduct(1L, "HP", 999.99, "Laptop", 3);
        Product p2 = createTestProduct(2L, "Asus", 899.99, "Laptop", 1);

        when(productService.findAll()).thenReturn(List.of(p1,p2));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value("HP"))
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void getBookById_existingBook_returnsBook() throws Exception {
        Product p1 = createTestProduct(1L, "HP", 999.99, "Laptop", 3);
        when(productService.findById(1L)).thenReturn(p1);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("HP"));
    }

    @Test
    void findById_wrongBook_error() throws Exception {
        when(productService.findById(999L)).thenThrow(new ResourceNotFoundException("Product", 999L));

        mockMvc.perform(get("/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void create_validRequest_givesObj() throws Exception {
        Product p1 = createTestProduct(3L, "Dell", 1299.99, "Laptop", 1);
        when(productService.create(any(Product.class))).thenReturn(p1);

        String content = """
                {
                        "name": "Dell",
                        "price": 1299.99,
                        "category": "Laptop",
                        "quantity": 1
                }
                """;

        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(3L))
                .andExpect(jsonPath("$.name").value("Dell"))
                .andExpect(jsonPath("$.quantity").value(1));

    }

    @Test
    void create_invalidBody_error() throws Exception {
        String body = """
                    {
                        "name": "Dell"
                    }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.messages.[?(@ == 'category: must not be blank')]").exists());
    }

    @Test
    void update_validBody_returnObj() throws Exception {
        Product p1 = createTestProduct(1L, "HP", 999.99, "Laptop", 5);
        String body = """
                   {
                           "name": "HP",
                           "price": 999.99,
                           "category": "Laptop",
                           "quantity": 5
                       }
                """;

        when(productService.update(eq(1L), any(Product.class))).thenReturn(p1);

        mockMvc.perform(put("/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("HP"));
    }

    @Test
    void delete_validObj_deletes() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());
    }


}
