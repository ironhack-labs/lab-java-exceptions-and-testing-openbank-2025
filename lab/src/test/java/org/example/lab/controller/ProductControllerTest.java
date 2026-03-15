package org.example.lab.controller;

import org.example.lab.exception.CustomerNotFoundException;
import org.example.lab.exception.InvalidPriceRangeException;
import org.example.lab.exception.ProductNotFoundException;
import org.example.lab.model.Customer;
import org.example.lab.model.Product;
import org.example.lab.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;



import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    ProductService productService;

    private Product createTestProduct(String name, double price, String category,int quantity){
        Product product = new Product();
        product.setName(name);
        product.setPrice(price);
        product.setCategory(category);
        product.setQuantity(quantity);
        return product;
    }
    @Test
    void getProducts_returnOk() throws Exception {

        Product product1 = createTestProduct("Laptop", 1200.0, "Electronics", 5);
        Product product2 = createTestProduct("Phone", 800.0, "Electronics", 10);

        when(productService.getAllProducts())
                .thenReturn(List.of(product1, product2));

        mockMvc.perform(get("/api/products"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Phone"));
    }

    @Test
    void getProductByName_returnProduct()throws Exception{
        Product product = createTestProduct("Laptop", 1200.0, "Electronics", 5);
        when(productService.getProductByName("Laptop")).thenReturn(product);
        mockMvc.perform(get("/api/products/Laptop"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1200.0))
                .andExpect(jsonPath("$.category").value("Electronics"))
                .andExpect(jsonPath("$.quantity").value(5));
    }

    @Test
    void getProductByName_notFound_returns404() throws Exception{
        when(productService.getProductByName("Laptop")).thenThrow(new ProductNotFoundException("Laptop"));

        mockMvc.perform(get("/api/products/Laptop"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with name: Laptop"));
    }

    @Test
    void getProductsByCategory_returnsOk()throws Exception{
        Product product1 = createTestProduct("Laptop", 1200.0, "Electronics", 5);
        Product product2 = createTestProduct("Phone", 800.0, "Electronics", 10);

        when(productService.getProductsByCategory("Electronics")).thenReturn(List.of(product1,product2));

        mockMvc.perform(get("/api/products/category/Electronics"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].category").value("Electronics"))
                .andExpect(jsonPath("$[1].category").value("Electronics"));
    }

    @Test
    void getProductsByCategory_returns404()throws Exception{
        when(productService.getProductsByCategory("Toys")).thenThrow(new ProductNotFoundException("Product not found"));

        mockMvc.perform(get("/api/products/category/Toys"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductsByPrice_returnsProducts() throws Exception {

        Product p1 = createTestProduct("Laptop", 1000.0, "Electronics", 5);
        Product p2 = createTestProduct("Phone", 800.0, "Electronics", 10);

        when(productService.getProductsByPrice(700, 1200))
                .thenReturn(List.of(p1, p2));

        mockMvc.perform(get("/api/products/price")
                        .param("min", "700")
                        .param("max", "1200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[1].name").value("Phone"));
    }

    @Test
    void getProductsByPrice_invalidRange_return400() throws Exception {

        when(productService.getProductsByPrice(1400, 1200)).thenThrow(new InvalidPriceRangeException("Minimum price cannot be greater than maximum price"));

        mockMvc.perform(get("/api/products/price")
                .param("min", "1000")
                .param("max", "500"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProduct_returnsCreated() throws Exception {
        Product created = createTestProduct("Laptop", 1000.0, "Electronics", 5);
        when(productService.addNewProduct(any(Product.class))).thenReturn(created);


        String requestBody = """
                    {
                        "name": "Laptop",
                        "price": 1000.0,
                        "category": "Electronics",
                        "quantity": 5
                    }
                    """;

        mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1000.0))
                .andExpect(jsonPath("$.category").value("Electronics"))
                .andExpect(jsonPath("$.quantity").value(5));

    }


    @Test
    void createProduct_invalidBody_returns400() throws Exception {

        String requestBody = """
            {
                "name": "",
                "price": 1200,
                "category": "Electronics",
                "quantity": 5
            }
            """;

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[?(@ == 'name: Product name is required')]").exists());
    }

    @Test
    void updateProduct_validRequest_returnsUpdatedProduct()throws Exception{
        Product updated = createTestProduct("Laptop",1000.0,"Electronics",5);

        when(productService.updateProduct(eq("Laptop"),any(Product.class))).thenReturn(updated);

        String requestBody = """
            {
                "name": "Laptop",
                "price": 1200,
                "category": "Electronics",
                "quantity": 5
            }
            """;
        mockMvc.perform(put("/api/products/Laptop").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"))
                .andExpect(jsonPath("$.price").value(1000.0))
                .andExpect(jsonPath("$.category").value("Electronics"))
                .andExpect(jsonPath("$.quantity").value(5));
    }


    @Test
    void deleteProduct_existingName_returnsNoContent() throws Exception {
        doNothing().when(productService).deleteProduct("Laptop");
        mockMvc.perform(delete("/api/products/Laptop"))
                .andExpect(status().isNoContent());
    }
    @Test
    void deleteProduct_notFound_returns404() throws Exception {

        doThrow(new ProductNotFoundException("Product not found: Iphone"))
                .when(productService).deleteProduct("Iphone");

        mockMvc.perform(delete("/api/products/Iphone"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found: Iphone"));
    }



}

