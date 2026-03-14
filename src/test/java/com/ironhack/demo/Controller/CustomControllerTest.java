package com.ironhack.demo.Controller;

import com.ironhack.demo.Exceptions.ResourceNotFoundException;
import com.ironhack.demo.Model.Customer;
import com.ironhack.demo.Service.CustomerService;
import com.ironhack.demo.dto.CreateCustomerRequest;
import jakarta.validation.constraints.Positive;
import org.assertj.core.util.Lists;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@WebMvcTest(CustomerController.class)
public class CustomControllerTest {
@Autowired
    private MockMvc mockMvc;

@MockitoBean
    private CustomerService customerService;
    @Test
    void CreateCustomerSuccesfully() throws Exception {
        Customer newOne = new Customer("Revan","abusovrevan@gmail.com");
        when(customerService.save(any(CreateCustomerRequest.class))).thenReturn(newOne);

        String requestBody = """
        {
          "name": "Revan",
          "email": "abusovrevan@gmail.com"
        }
        """;
        mockMvc.perform(post("/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Revan"))
                .andExpect(jsonPath("$.email").value("abusovrevan@gmail.com"));
    }
    @Test
    void  creatCustomerFailed()throws Exception {

        String requestBody = """
        {
          "name": "Revan",
          "email": "wrong bladkafkf",
          "age": 19,
          "adress": "baku"
        }
        """;
        mockMvc.perform(post("/customers").
                contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).
                andExpect(status().isBadRequest());
    }
   @Test
   void getAllCustomersSuccesfully()throws Exception{
        Customer customer=new Customer("Revan","abusovrevan@gmail.com");
        List<Customer> customers= List.of(customer);
        when(customerService.getAllCustomers()).thenReturn(customers);

        mockMvc.perform(get("/customers")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Revan"))
                .andExpect(jsonPath("$[0].email").value("abusovrevan@gmail.com"));
        }
@Test
void getAllCustomersFail()throws Exception{
        when(customerService.getAllCustomers()).thenReturn(List.of());
        mockMvc.perform(get("/customers")).andExpect(status().isOk());
}
@Test
void getCustomerByEmailSuccesfully()throws Exception{
    Customer customer=new Customer("Revan","abusovrevan@gmail.com");
    when(customerService.getCustomerByEmail("abusovrevan@")).thenReturn(customer);

    mockMvc.perform(get("/customers/abusovrevan@")).
            andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("abusovrevan@gmail.com"));
}
@Test
void updateCustomerSuccesfully() throws Exception{
    Customer customer=new Customer("Revan","abusovrevan@gmail.com");
    when(customerService.updateCustomer(eq("abusovrevan@gmail.com"),any(CreateCustomerRequest.class))).thenReturn(customer);

    String requestBody = """
        {
          "name": "Revan",
          "email": "abusovrevan@gmail.com",
          "age": 19,
          "adress": "baku"
        }
        """;
mockMvc.perform(put("/customers/abusovrevan@gmail.com").contentType(MediaType.APPLICATION_JSON).content(requestBody))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value("abusovrevan@gmail.com"));

}
@Test
    void updateCustomerNotFound() throws Exception {
    String requestBody = """
        {
          "name": "Revan",
          "email": "wrongsvjs",
          "age": 19,
          "adress": "baku"
        }
        """;
        when(customerService.updateCustomer(eq("abusovrevan@gmail.com"), any(CreateCustomerRequest.class)))
                .thenThrow(new RuntimeException("Customer not found"));
        mockMvc.perform(put("/api/customers/{email}", "abusovrevan@gmail.com").contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)).andExpect(status().isNotFound());
    }
@Test
    void deleteCustomerSuccesfully() throws Exception{
        doNothing().when(customerService).deleteCustomer("abusovrevan@gmail.com");
        mockMvc.perform(delete("/customers/abusovrevan@gmail.com")).andExpect(status().isNoContent());
}
@Test
    void deleteCustomerFail() throws Exception{
        doThrow(new ResourceNotFoundException("this procces failed"))
                .when(customerService).deleteCustomer("abusovrevan@gmail");
        mockMvc.perform(delete("/customers/abusovrevan@gmail.com")).andExpect(status().isNoContent());
}










    }



