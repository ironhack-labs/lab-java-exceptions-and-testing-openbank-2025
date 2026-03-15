package com.ironhack.labjavaspringbootrestapi.controller;

import com.ironhack.labjavaspringbootrestapi.model.Customer;
import com.ironhack.labjavaspringbootrestapi.service.CustomerService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
public class CustomerControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @Autowired
    private CustomerService customerService;

    @BeforeEach
    void setUp() {

        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();


        customerService.create(new Customer("Ali", "ali@mail.com", 25, "Baku"));
    }

    @AfterEach
    void tearDown() {

        try { customerService.delete("ali@mail.com"); } catch (Exception e) {}
        try { customerService.delete("new@mail.com"); } catch (Exception e) {}
    }

    @Test
    void getAll_returnsOk() throws Exception {

        String expectedJson = "[{\"name\":\"Ali\",\"email\":\"ali@mail.com\",\"age\":25,\"address\":\"Baku\"}]";

        mockMvc.perform(get("/customers"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void getByEmail_existingEmail_returnsCustomer() throws Exception {
        String expectedJson = "{\"name\":\"Ali\",\"email\":\"ali@mail.com\",\"age\":25,\"address\":\"Baku\"}";

        mockMvc.perform(get("/customers/ali@mail.com"))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void create_validRequest_returns201() throws Exception {
        String requestBody = """
                {
                    "name": "New Customer",
                    "email": "new@mail.com",
                    "age": 20,
                    "address": "Sumqayit"
                }
                """;

        String expectedJson = "{\"name\":\"New Customer\",\"email\":\"new@mail.com\",\"age\":20,\"address\":\"Sumqayit\"}";

        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void update_validRequest_returnsUpdatedCustomer() throws Exception {
        String requestBody = """
                {
                    "name": "Ali Updated",
                    "email": "ali@mail.com",
                    "age": 26,
                    "address": "Baku Updated"
                }
                """;

        String expectedJson = "{\"name\":\"Ali Updated\",\"email\":\"ali@mail.com\",\"age\":26,\"address\":\"Baku Updated\"}";

        mockMvc.perform(put("/customers/ali@mail.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().json(expectedJson));
    }

    @Test
    void request_missingParameters_returns400() throws Exception {


        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("Bad Request Format"))
                .andExpect(status().is(400))
                .andExpect(status().reason(containsString("Bad Request")));
    }
}