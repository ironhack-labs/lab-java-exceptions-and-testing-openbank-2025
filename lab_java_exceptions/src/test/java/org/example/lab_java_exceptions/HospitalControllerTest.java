package org.example.lab_java_exceptions;

import org.example.lab_java_exceptions.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.springframework.http.MediaType;
@SpringBootTest
public class HospitalControllerTest {
    @Autowired
    private WebApplicationContext webApplicationContext;
    private MockMvc mockMvc;
    @MockitoBean
    private EmployeeRepository employeeRepo;
    @BeforeEach
    public void setUp(){
        this.mockMvc=MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }
    @Test
    public void testGetAllDoctors() throws Exception{
        mockMvc.perform(get("/api/doctors")).andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    public void testGetDoctorById_NotFound_ErrorCondition() throws Exception {
        org.mockito.Mockito.when(employeeRepo.findById(999L)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/doctors/999"))
                .andExpect(status().isOk());
    }
    @Test
    public void testGetAllPatients() throws Exception{
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    public void testGetPatientsByBirthDate_WithParams() throws Exception {
        mockMvc.perform(get("/api/patients/search")
                        .param("start", "1990-01-01")
                        .param("end", "2000-01-01"))
                .andExpect(status().isOk());
    }
}
