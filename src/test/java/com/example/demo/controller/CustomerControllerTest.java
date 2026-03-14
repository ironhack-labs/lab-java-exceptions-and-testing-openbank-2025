package com.example.demo.controller;

import com.example.demo.dto.CustomerDTO;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.CustomerMapper;
import com.example.demo.model.Customer;
import com.example.demo.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private CustomerMapper customerMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String API_KEY = "123456";
    private static final String INVALID_KEY = "wrong";

    private CustomerDTO sampleDTO;
    private Customer sampleEntity;

    @BeforeEach
    void setUp() {
        sampleDTO = new CustomerDTO("Alice Smith", "alice@example.com", 30, "123 Main St");
        sampleEntity = new Customer("Alice Smith", "alice@example.com", 30, "123 Main St");

        // Default mapper stubs
        when(customerMapper.toEntity(any(CustomerDTO.class))).thenReturn(sampleEntity);
        when(customerMapper.toDTO(any(Customer.class))).thenReturn(sampleDTO);
    }

    // ─────────────────────────────────────────────
    // POST /customers
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("POST /customers - 201 Created with valid data and valid API key")
    void addCustomer_ValidRequest_Returns201() throws Exception {
        doNothing().when(customerService).addCustomer(any(Customer.class));

        mockMvc.perform(post("/customers")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().string("Customer added successfully!"));
    }

    @Test
    @DisplayName("POST /customers - 401 Unauthorized when API key is missing")
    void addCustomer_MissingApiKey_Returns401() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("Invalid or missing API key"));
    }

    @Test
    @DisplayName("POST /customers - 401 Unauthorized when API key is wrong")
    void addCustomer_WrongApiKey_Returns401() throws Exception {
        mockMvc.perform(post("/customers")
                        .header("API-Key", INVALID_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("POST /customers - 400 Bad Request when name is blank")
    void addCustomer_BlankName_Returns400() throws Exception {
        CustomerDTO invalid = new CustomerDTO("", "alice@example.com", 25, "Street");

        mockMvc.perform(post("/customers")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name cannot be blank"));
    }

    @Test
    @DisplayName("POST /customers - 400 Bad Request when email is invalid")
    void addCustomer_InvalidEmail_Returns400() throws Exception {
        CustomerDTO invalid = new CustomerDTO("Alice", "not-an-email", 25, "Street");

        mockMvc.perform(post("/customers")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").exists());
    }

    @Test
    @DisplayName("POST /customers - 400 Bad Request when age is under 18")
    void addCustomer_AgeTooYoung_Returns400() throws Exception {
        CustomerDTO invalid = new CustomerDTO("Alice", "alice@example.com", 16, "Street");

        mockMvc.perform(post("/customers")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.age").value("Age must be at least 18"));
    }

    // ─────────────────────────────────────────────
    // GET /customers
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /customers - 200 OK returns list of customers")
    void getAllCustomers_ValidKey_Returns200() throws Exception {
        List<Customer> entities = Arrays.asList(sampleEntity);
        when(customerService.getAllCustomers()).thenReturn(entities);

        mockMvc.perform(get("/customers")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("alice@example.com"));
    }

    @Test
    @DisplayName("GET /customers - 200 OK returns empty list when no customers")
    void getAllCustomers_Empty_Returns200EmptyList() throws Exception {
        when(customerService.getAllCustomers()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/customers")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("GET /customers - 401 Unauthorized when API key is missing")
    void getAllCustomers_MissingKey_Returns401() throws Exception {
        mockMvc.perform(get("/customers"))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // GET /customers/{email}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("GET /customers/{email} - 200 OK when customer exists")
    void getCustomerByEmail_Exists_Returns200() throws Exception {
        when(customerService.getCustomerByEmail("alice@example.com")).thenReturn(sampleEntity);

        mockMvc.perform(get("/customers/alice@example.com")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));
    }

    @Test
    @DisplayName("GET /customers/{email} - 404 Not Found when customer does not exist")
    void getCustomerByEmail_NotFound_Returns404() throws Exception {
        when(customerService.getCustomerByEmail("ghost@example.com")).thenReturn(null);

        mockMvc.perform(get("/customers/ghost@example.com")
                        .header("API-Key", API_KEY))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer with email 'ghost@example.com' not found"));
    }

    @Test
    @DisplayName("GET /customers/{email} - 401 Unauthorized with bad API key")
    void getCustomerByEmail_BadKey_Returns401() throws Exception {
        mockMvc.perform(get("/customers/alice@example.com")
                        .header("API-Key", INVALID_KEY))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // PUT /customers/{email}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("PUT /customers/{email} - 200 OK when customer exists and update is valid")
    void updateCustomer_ValidRequest_Returns200() throws Exception {
        when(customerService.updateCustomer(eq("alice@example.com"), any(Customer.class))).thenReturn(true);

        mockMvc.perform(put("/customers/alice@example.com")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer successfully updated!"));
    }

    @Test
    @DisplayName("PUT /customers/{email} - 404 Not Found when customer does not exist")
    void updateCustomer_NotFound_Returns404() throws Exception {
        when(customerService.updateCustomer(eq("ghost@example.com"), any(Customer.class))).thenReturn(false);

        mockMvc.perform(put("/customers/ghost@example.com")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer with email 'ghost@example.com' not found"));
    }

    @Test
    @DisplayName("PUT /customers/{email} - 400 Bad Request when body is invalid")
    void updateCustomer_InvalidBody_Returns400() throws Exception {
        CustomerDTO invalid = new CustomerDTO("", "bad-email", 15, "");

        mockMvc.perform(put("/customers/alice@example.com")
                        .header("API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /customers/{email} - 401 Unauthorized with missing API key")
    void updateCustomer_MissingKey_Returns401() throws Exception {
        mockMvc.perform(put("/customers/alice@example.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleDTO)))
                .andExpect(status().isUnauthorized());
    }

    // ─────────────────────────────────────────────
    // DELETE /customers/{email}
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /customers/{email} - 200 OK when customer exists")
    void deleteCustomer_Exists_Returns200() throws Exception {
        when(customerService.deleteCustomer("alice@example.com")).thenReturn(true);

        mockMvc.perform(delete("/customers/alice@example.com")
                        .header("API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().string("Customer successfully deleted!"));
    }

    @Test
    @DisplayName("DELETE /customers/{email} - 404 Not Found when customer does not exist")
    void deleteCustomer_NotFound_Returns404() throws Exception {
        when(customerService.deleteCustomer("nobody@example.com")).thenReturn(false);

        mockMvc.perform(delete("/customers/nobody@example.com")
                        .header("API-Key", API_KEY))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Customer with email 'nobody@example.com' not found"));
    }

    @Test
    @DisplayName("DELETE /customers/{email} - 401 Unauthorized with missing API key")
    void deleteCustomer_MissingKey_Returns401() throws Exception {
        mockMvc.perform(delete("/customers/alice@example.com"))
                .andExpect(status().isUnauthorized());
    }
}