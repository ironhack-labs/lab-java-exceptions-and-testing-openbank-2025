package com.ironhack.labjavaexceptionsandtestingopenbank2025.controller;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.UpdateCustomerRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private CustomerResponse createTestCustomer(Long id, String name, String email, int age) {
        return new CustomerResponse(id, name, email, age, "Nizami street 12, Baku");
    }

    @Test
    void getAll_returnsOk() throws Exception {
        CustomerSummary s1 = new CustomerSummary(1L, "Farid Aliyev");
        CustomerSummary s2 = new CustomerSummary(2L, "Sevinc Mammadova");

        when(customerService.getAll()).thenReturn(List.of(s1, s2));

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Farid Aliyev"))
                .andExpect(jsonPath("$[1].name").value("Sevinc Mammadova"));
    }

    @Test
    void getAll_byEmail_returnsOk() throws Exception {
        CustomerResponse customer = createTestCustomer(1L, "Farid Aliyev", "farid@mail.com", 28);

        when(customerService.findByEmail("farid@mail.com")).thenReturn(customer);

        mockMvc.perform(get("/customers").param("email", "farid@mail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Farid Aliyev"));
    }

    @Test
    void getById_validId_returnsOk() throws Exception {
        CustomerResponse customer = createTestCustomer(1L, "Farid Aliyev", "farid@mail.com", 28);

        when(customerService.findById(1L)).thenReturn(customer);

        mockMvc.perform(get("/customers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Farid Aliyev"))
                .andExpect(jsonPath("$.email").value("farid@mail.com"));
    }

    @Test
    void create_validBody_returnsCreated() throws Exception {
        CustomerResponse created = createTestCustomer(3L, "Kamran Huseynov", "kamran@mail.com", 30);

        when(customerService.create(any(CreateCustomerRequest.class))).thenReturn(created);

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kamran Huseynov",
                                  "email": "kamran@mail.com",
                                  "age": 30,
                                  "address": "Rasul Rza street 5, Baku"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Kamran Huseynov"))
                .andExpect(jsonPath("$.email").value("kamran@mail.com"));
    }

    @Test
    void create_blankName_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "kamran@mail.com",
                                  "age": 30,
                                  "address": "Rasul Rza street 5, Baku"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_invalidEmail_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kamran Huseynov",
                                  "email": "not-valid-email",
                                  "age": 30,
                                  "address": "Rasul Rza street 5, Baku"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_underageAge_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kamran Huseynov",
                                  "email": "kamran@mail.com",
                                  "age": 16,
                                  "address": "Rasul Rza street 5, Baku"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_blankAddress_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kamran Huseynov",
                                  "email": "kamran@mail.com",
                                  "age": 30,
                                  "address": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_validBody_returnsOk() throws Exception {
        CustomerResponse updated = createTestCustomer(1L, "Farid Aliyev Updated", "farid@mail.com", 35);

        when(customerService.update(eq(1L), any(UpdateCustomerRequest.class))).thenReturn(updated);

        mockMvc.perform(put("/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Farid Aliyev Updated",
                                  "email": "farid@mail.com",
                                  "age": 35,
                                  "address": "Istiglaliyyat street 3, Baku"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Farid Aliyev Updated"))
                .andExpect(jsonPath("$.age").value(35));
    }

    @Test
    void delete_validId_returns204() throws Exception {
        doNothing().when(customerService).delete(1L);

        mockMvc.perform(delete("/customers/1"))
                .andExpect(status().isNoContent());
    }
}