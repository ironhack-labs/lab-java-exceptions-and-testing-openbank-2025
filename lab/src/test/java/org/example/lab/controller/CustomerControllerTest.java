package org.example.lab.controller;
import org.example.lab.exception.CustomerNotFoundException;
import org.example.lab.model.Customer;
import org.example.lab.service.CustomerService;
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
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerController.class)
public class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private Customer createTestCustomer(String name, String email, int age, String address){
        Customer customer = new Customer();
        customer.setName(name);
        customer.setAge(age);
        customer.setEmail(email);
        customer.setAddress(address);
        return customer;
    }

    @Test
    void getCustomer_returnOk() throws Exception{
        Customer customer1 = createTestCustomer("Elcin","elcin@gmail.com",19,"Baku");
        Customer customer2 = createTestCustomer("Cavad","cavad@gmail.com",20,"Imisli");
        when(customerService.getAllCustomers()).thenReturn(List.of(customer1,customer2));

        mockMvc.perform(get("/api/customer/"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Elcin"))
                .andExpect(jsonPath("$[1].name").value("Cavad"));
    }

    @Test
    void getCustomerByEmail_returnsCustomer() throws Exception{
        Customer customer1 = createTestCustomer("Elcin","elcin@gmail.com",19,"Baku");
        when(customerService.getCustomerByEmail("elcin@gmail.com")).thenReturn(customer1);

        mockMvc.perform(get("/api/customer/elcin@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Elcin"))
                .andExpect(jsonPath("$.email").value("elcin@gmail.com"))
                .andExpect(jsonPath("$.age").value(19))
                .andExpect(jsonPath("$.address").value("Baku"));
    }

    @Test
    void getCustomerByEmail_notFound_returns404() throws Exception{
        when(customerService.getCustomerByEmail("elvin@gmail.com")).thenThrow(new CustomerNotFoundException("elvin@gmail.com"));

        mockMvc.perform(get("/api/customer/elvin@gmail.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer not found with email: elvin@gmail.com"));
    }

    @Test
    void createCustomer_returnsCreated() throws Exception {
        Customer created = createTestCustomer("Elcin","elcin@gmail.com",19,"Baku");
        when(customerService.addCustomer(any(Customer.class))).thenReturn(created);


        String requestBody = """
                    {
                        "name": "Elcin",
                        "email": "elcin@gmail.com",
                        "age": 19,
                        "address": "Baku"
                    }
                    """;

        mockMvc.perform(post("/api/customer").contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Elcin"))
                .andExpect(jsonPath("$.email").value("elcin@gmail.com"))
                .andExpect(jsonPath("$.age").value(19))
                .andExpect(jsonPath("$.address").value("Baku"));

    }
    @Test
    void createCustomer_invalidBody_returns400() throws Exception {
        String requestBody = """
                    {
                        "name": "",
                        "email": "elcin@gmail.com",
                        "age": 19,
                        "address": "Baku"
                    }
                    """;

        mockMvc.perform(post("/api/customer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[?(@ == 'name: customer name is required')]").exists());
    }

    @Test
    void updateCustomer_validRequest_returnsUpdatedCustomer() throws Exception {
        Customer updated  = createTestCustomer("Elvin","elvin@gmail.com",18,"Imisli");
        when(customerService.updateCustomer(eq("elvin@gmail.com"),any(Customer.class))).thenReturn(updated);

        String requestBody = """
                    {
                        "name": "Elvin",
                        "email": "elvin@gmail.com",
                        "age": 18,
                        "address": "Imisli"
                    }
                    """;
        mockMvc.perform(put("/api/customer/elvin@gmail.com")
                        .contentType(MediaType.APPLICATION_JSON).content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Elvin"))
                .andExpect(jsonPath("$.email").value("elvin@gmail.com"))
                .andExpect(jsonPath("$.age").value(18))
                .andExpect(jsonPath("$.address").value("Imisli"));
    }

    @Test
    void deleteCustomer_existingEmail_returnsNoContent() throws Exception {
        doNothing().when(customerService).delete("elcin@gmail.com");
        mockMvc.perform(delete("/api/customer/elcin@gmail.com"))
                .andExpect(status().isNoContent());
    }
    @Test
    void deleteCustomer_notFound_returns404() throws Exception {
        doThrow(new CustomerNotFoundException("elmin@gmail.com"))
                .when(customerService).delete("elmin@gmail.com");
        mockMvc.perform(delete("/api/customer/elcin@gmail.com"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Customer not found with email: elmin@gmail.com"));
    }
}
