package com.example.LAB_Testing;

import com.example.LAB_Testing.model.Customer;
import com.example.LAB_Testing.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CustomerControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private CustomerService customerService;
    @Autowired
    private ObjectMapper objectMapper;
    @Test
    public void testGetCustomerByEmail_Succes() throws Exception{
        Customer customer=new Customer();
        customer.setEmail("forthetest@gmail.com");
        customer.setName("Test User");

        when(customerService.getByEmail("forthetest@gmail.com")).thenReturn(Optional.of(customer));
        mockMvc.perform(get("/customers/forthetest@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("forthetest@gmail.com"));
    }

    @Test
    public void testGetCustomerByEmail_NotFound() throws Exception{
        when(customerService.getByEmail("nonexistent@gmail.com")).thenReturn(Optional.empty());
        mockMvc.perform(get("/customers/nonexistent@gmail.com"))
                .andExpect(status().isNotFound());
    }
    @Test
    public void testCreateCustomer_ValidationFailed() throws Exception{
        Customer invalidCustomer=new Customer();
        invalidCustomer.setAge(10);
        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCustomer)))
                .andExpect(status().isBadRequest());

    }
}
