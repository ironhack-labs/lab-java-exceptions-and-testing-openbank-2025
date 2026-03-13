package com.ironhack.controller;

import com.ironhack.dto.request.CustomerRequest;
import com.ironhack.dto.response.CustomerResponse;
import com.ironhack.exception.NotFoundException;
import com.ironhack.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    private CustomerResponse createTestCustomer(UUID id, String name, String email, Integer age) {
        return new CustomerResponse(
                id,
                name,
                email,
                age,
                "Address"
        );
    }

    @Test
    void createCustomer_validRequest_returnsCreated() throws Exception {
        UUID id = UUID.randomUUID();

        CustomerRequest request =
                new CustomerRequest("Omar", "test@mail.com", 19, "Address");

        CustomerResponse response =
                createTestCustomer(id, "Omar", "test@mail.com", 19);

        when(customerService.create(any(CustomerRequest.class))).thenReturn(response);

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Omar"))
                .andExpect(jsonPath("$.email").value("test@mail.com"))
                .andExpect(jsonPath("$.age").value(19))
                .andExpect(jsonPath("$.address").value("Address"));
    }

    @Test
    void createCustomer_invalidRequest_returnsBadRequest() throws Exception {
        CustomerRequest request =
                new CustomerRequest(null, null, 17, null);

        mockMvc.perform(post("/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    void getCustomerById_existingId_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();

        CustomerResponse response = createTestCustomer(id, "Omar", "test@mail.com", 19);

        when(customerService.getById(id)).thenReturn(response);

        mockMvc.perform(get("/v1/customers/{id}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Omar"))
                .andExpect(jsonPath("$.email").value("test@mail.com"))
                .andExpect(jsonPath("$.age").value(19))
                .andExpect(jsonPath("$.address").value("Address"));
    }

    @Test
    void getCustomerById_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(customerService.getById(id))
                .thenThrow(new NotFoundException("Customer with id " + id + " not found"));

        mockMvc.perform(get("/v1/customers/{id}", id))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void getCustomers_returnsList() throws Exception {
        CustomerResponse c1 =
                createTestCustomer(UUID.randomUUID(), "Omar", "test@mail.com", 19);
        CustomerResponse c2 =
                createTestCustomer(UUID.randomUUID(), "Ali", "ali@mail.com", 19);

        when(customerService.getCustomers(null))
                .thenReturn(List.of(c1, c2));

        mockMvc.perform(get("/v1/customers"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Omar"))
                .andExpect(jsonPath("$[1].name").value("Ali"));
    }

    @Test
    void getCustomers_withEmailFilter_returnsFilteredList() throws Exception {
        CustomerResponse c =
                createTestCustomer(UUID.randomUUID(), "Omar", "test@mail.com", 19);

        when(customerService.getCustomers("test@mail.com"))
                .thenReturn(List.of(c));

        mockMvc.perform(get("/v1/customers")
                        .param("email", "test@mail.com"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("test@mail.com"));
    }

    @Test
    void updateCustomer_existingId_returnsOk() throws Exception {
        UUID id = UUID.randomUUID();

        CustomerRequest request =
                new CustomerRequest("Ali", "ali@mail.com", 19, "Address");

        CustomerResponse response =
                createTestCustomer(id, "Ali", "ali@mail.com", 19);

        when(customerService.update(eq(id), any(CustomerRequest.class))).thenReturn(response);

        mockMvc.perform(put("/v1/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ali"))
                .andExpect(jsonPath("$.email").value("ali@mail.com"));
    }

    @Test
    void updateCustomer_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        CustomerRequest request =
                new CustomerRequest("Omar", "test@mail.com", 19, "Address");

        when(customerService.update(eq(id), any(CustomerRequest.class)))
                .thenThrow(new NotFoundException("Customer with id " + id + " not found"));

        mockMvc.perform(put("/v1/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCustomer_existingId_returnsNoContent() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(customerService).delete(id);

        mockMvc.perform(delete("/v1/customers/{id}", id))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(customerService).delete(id);
    }

    @Test
    void deleteCustomer_nonExistingId_returnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        doThrow(new NotFoundException("Customer with id " + id + " not found"))
                .when(customerService).delete(id);

        mockMvc.perform(delete("/v1/customers/{id}", id))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
}