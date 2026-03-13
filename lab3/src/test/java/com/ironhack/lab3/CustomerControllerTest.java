package com.ironhack.lab3;


import com.ironhack.lab3.controller.CustomerController;
import com.ironhack.lab3.model.Customer;
import com.ironhack.lab3.service.CustomerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest (CustomerController.class)
public class CustomerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomerService customerService;

    private Customer createTestCustomer (String name, String email, int age, String address){
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setAge(age);
        customer.setAddress(address);
        return customer;
    }

    //Test
    // GET /api/customers
    @Test
    void getCustomers_returnsOk() throws Exception {

        // Arrange
        Customer c1 = createTestCustomer("Ali","ali@mail.com",25,"Baku");
        Customer c2 = createTestCustomer("Leyla","leyla@mail.com",22,"Baku");

        when(customerService.findAll()).thenReturn(List.of(c1,c2));

        // Act & Assert
        mockMvc.perform(get("/api/customers"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ali"))
                .andExpect(jsonPath("$[1].name").value("Leyla"));
    }

    // POST /api/customers
    @Test
    void createCustomer_returnsOk() throws Exception {

        // Arrange
        Customer customer = createTestCustomer("Ali","ali@gmail.com",25,"Baku");

        when(customerService.create(customer)).thenReturn(customer);

        // Act & Assert
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                        "name":"Ali",
                        "email":"ali@mail.com",
                        "age":25,
                        "address":"Baku"
                        }
                        """))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ali"))
                .andExpect(jsonPath("$.email").value("ali@gmail.com"));
    }
}
