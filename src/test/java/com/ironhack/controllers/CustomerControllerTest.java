package com.ironhack.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ironhack.models.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CustomerControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    public CustomerControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void createCustomer_ValidData_Returns201() throws Exception {
        Customer newCustomer = new Customer();
        newCustomer.setName("Alice");
        newCustomer.setEmail("alice@mail.com");
        newCustomer.setAge(25);
        newCustomer.setAddress("123 Main St");

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCustomer)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("alice@mail.com"));
    }

    @Test
    void getAllCustomers_Returns200() throws Exception {
        Customer c = new Customer(); c.setName("Bob"); c.setEmail("bob@mail.com");
        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(c)));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Bob"));
    }

    @Test
    void getCustomerByEmail_CustomerExists_Returns200() throws Exception {
        Customer c = new Customer(); c.setName("Charlie"); c.setEmail("charlie@mail.com");
        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(c)));

        mockMvc.perform(get("/customers/charlie@mail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Charlie"));
    }

    @Test
    void updateCustomer_CustomerExists_Returns200() throws Exception {
        // Arrange: Create initial customer
        Customer original = new Customer(); original.setName("Dave"); original.setEmail("dave@mail.com");
        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(original)));

        Customer updated = new Customer(); updated.setName("Super Dave"); updated.setEmail("dave@mail.com"); updated.setAge(30);

        mockMvc.perform(put("/customers/dave@mail.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Super Dave"));
    }

    @Test
    void deleteCustomer_CustomerExists_Returns204() throws Exception {
        Customer c = new Customer(); c.setName("Eve"); c.setEmail("eve@mail.com");
        mockMvc.perform(post("/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(c)));

        mockMvc.perform(delete("/customers/eve@mail.com"))
                .andExpect(status().isNoContent());
    }


    @Test
    void getCustomerByEmail_DoesNotExist_Returns404() throws Exception {mockMvc.perform(get("/customers/nobody@mail.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCustomer_DoesNotExist_Returns404() throws Exception {
        Customer dummy = new Customer(); dummy.setName("Ghost"); dummy.setEmail("ghost@mail.com");

        mockMvc.perform(put("/customers/ghost@mail.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dummy)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCustomer_DoesNotExist_Returns404() throws Exception {
        mockMvc.perform(delete("/customers/ghost@mail.com"))
                .andExpect(status().isNotFound());
    }
}