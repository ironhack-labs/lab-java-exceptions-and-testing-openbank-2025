package org.example.lab_java_exceptions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
public class ProductControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp(){
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testGetProducts_WithCorrectHeader() throws Exception {
        mockMvc.perform(get("/api/products")
                        .header("API-Key", "123456")) // Düzgün key
                .andExpect(status().isOk());
    }

    @Test
    public void testGetProducts_WithWrongHeader_Error() throws Exception {
        mockMvc.perform(get("/api/products")
                        .header("API-Key", "sehv-key")) // Səhv key
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testCreateProduct_Success() throws Exception{
        String productJson="{\"name\":\"Laptop\", \"category\":\"Electronics\", \"price\":1200.0,\"quantity\":10}";
        mockMvc.perform(post("/api/products")
                        .header("API-Key", "123456")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(productJson))
                .andExpect(status().isOk());

    }
    @Test
    public void testDeleteProduct_Success() throws Exception {
        mockMvc.perform(delete("/api/products/Laptop")
                        .header("API-Key", "123456"))
                .andExpect(status().isOk());
    }
    @Test
    public void testUpdateProduct_Success() throws Exception {
        String updateJson = "{\"name\":\"Laptop Pro\", \"category\":\"Electronics\", \"price\":1500.0,\"quantity\":10}";

        mockMvc.perform(put("/api/products/Laptop")
                        .header("API-Key", "123456")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetProducts_WithWrongHeader_Reason() throws Exception {
        mockMvc.perform(get("/api/products")
                        .header("API-Key", "wrong"))
                .andExpect(status().isInternalServerError());
    }
}
