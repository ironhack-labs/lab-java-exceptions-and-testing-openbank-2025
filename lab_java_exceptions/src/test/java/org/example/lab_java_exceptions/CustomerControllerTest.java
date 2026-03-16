package org.example.lab_java_exceptions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
public class CustomerControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp(){
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testCreateCustomer_Success() throws Exception {
        String json ="{\"name\":\"Orxan\", \"email\":\"orxan123@test.com\", \"age\":25, \"address\":\"Baku, Azerbaijan\"}";
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetCustomerByEmail_Error() throws Exception {
        mockMvc.perform(get("/api/customers/yoxdur@test.com"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testCreateCustomer_BadRequest() throws Exception {
        String invalidJson = "{\"name\":\"Orxan\", \"email\":\"test@mail.com\", \"age\":10, \"address\":\"\"}";

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().is(400));
    }
}
