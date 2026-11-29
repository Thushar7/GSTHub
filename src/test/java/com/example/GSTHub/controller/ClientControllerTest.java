package com.example.GSTHub.controller;

import com.example.GSTHub.Controller.ClientController;
import com.example.GSTHub.Controller.GlobalExceptionHandler;
import com.example.GSTHub.DTO.ApiDtos.ClientResponse;
import com.example.GSTHub.Service.ClientService;
import com.example.GSTHub.Service.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDateTime;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {
    @Mock ClientService service;
    MockMvc mvc;

    @BeforeEach void setup() {
        mvc=MockMvcBuilders.standaloneSetup(new ClientController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    @Test void createReturns201AndLocation() throws Exception {
        ClientResponse response=new ClientResponse(7L,"C-007","Example Pvt Ltd",null,"ABCDE1234F",null,"9876543210","gst@example.test",null,"Karnataka","ACTIVE",LocalDateTime.now(),LocalDateTime.now());
        when(service.create(any())).thenReturn(response);
        String request="""
                {"clientCode":"C-007","businessName":"Example Pvt Ltd","pan":"ABCDE1234F","phone":"9876543210","email":"gst@example.test","state":"Karnataka","status":"ACTIVE"}
                """;
        mvc.perform(post("/api/v1/clients").contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated()).andExpect(header().string("Location","http://localhost/api/v1/clients/7"))
                .andExpect(jsonPath("$.id").value(7)).andExpect(jsonPath("$.businessName").value("Example Pvt Ltd"));
    }

    @Test void missingClientReturns404() throws Exception {
        when(service.get(999L)).thenThrow(new ResourceNotFoundException("Client 999 not found"));
        mvc.perform(get("/api/v1/clients/999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Client 999 not found"));
    }
}
