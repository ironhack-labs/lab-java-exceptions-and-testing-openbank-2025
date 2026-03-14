package com.ironhack.demo.Controller;

import com.ironhack.demo.Exceptions.ResourceNotFoundException;
import com.ironhack.demo.Model.Product;
import com.ironhack.demo.Service.ProductService;
import com.ironhack.demo.dto.CreatProductRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {
    @Autowired
   private MockMvc mockMvc;
    @MockitoBean
    private ProductService productService;

    @Test
    void shouldAddProductSuccessfully() throws Exception {
        Product product = new Product();
        product.setName("Laptop");
        product.setCategory("Electronics");
        when(productService.addProduct(any(CreatProductRequest.class))).thenReturn(product);
        String requestBody = """
                {
                  "name": "Laptop",
                  "category": "Electronics"
                }
                """;
        mockMvc.perform(post("/products").header("API-Key", "test-key").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.category").value("Electronics"));

    }
    @Test
    void shouldGetAllProducts() throws Exception {
        Product product = new Product();
        product.setName("Laptop");
        product.setCategory("Electronics");
        when(productService.getAllproducts()).thenReturn(List.of(product));

        mockMvc.perform(get("/products").header("API-Key", "test-key"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].category").value("Electronics"))
                .andExpect(jsonPath("$[0].name").value("Laptop"));
    }
    @Test
    void shouldGetProductByNameSuccessfully() throws Exception {
        Product product=new Product();
        product.setName("Laptop");
        product.setCategory("electronics");
        product.setPrice(12);
        product.setQuanity(3);
        when(productService.getProductByName("Laptop")).thenReturn(product);

        mockMvc.perform(get("/products/Laptop").header("API-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.category").value("electronics"))
                .andExpect(jsonPath("$.price").value(12))
                .andExpect(jsonPath("$.quanity").value(3));
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {
        when(productService.getProductByName("Mouse")).thenReturn(null);

        mockMvc.perform(get("/products/Mouse").header("API-Key", "test-key"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateProductSuccessfully() throws Exception {
       Product product= new Product();
       product.setName("Laptop");
       product.setCategory("Electronics");
       product.setPrice(2566);
       product.setQuanity(7);
        when(productService.productUpdate(any(CreatProductRequest.class), eq("Laptop")))
                .thenReturn(product);
        String requestBody = """
                {
                  "name": "Laptop",
                  "category": "Electronics"
                }
                """;
        mockMvc.perform(put("/products/Laptop").header("API-Key", "test-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.category").value("Electronics"))
                .andExpect(jsonPath("$.price").value(2566))
                .andExpect(jsonPath("$.quanity").value(7));
    }
    @Test
    void shouldReturnUpdatinggProduct() throws Exception {
        when(productService.productUpdate(any(),eq("Mouse")))
                .thenReturn(null);
        String requestBody ="""
               {
                  "name": "Laptop",
                  "category": "Accessories"             
                }
                """;
        mockMvc.perform(put("/products/Mouse").header("API-Key", "test-key")
                .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }
    @Test
    void shouldDeleteProductSuccessfully() throws Exception {
        doNothing().when(productService).deleteProduct("Laptop");

        mockMvc.perform(delete("/products/Laptop").header("API-Key", "test-key"))
                .andExpect(status().isNoContent());
    }
    @Test
    void deleteProductFail() throws Exception {
        doThrow(new ResourceNotFoundException("this procces failed")).when(productService).deleteProduct("Laptop");
        mockMvc.perform(delete("/products/Laptop").header("API-Key", "test-key"))
                .andExpect(status().isNotFound());

    }

}
