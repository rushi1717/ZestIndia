package com.productapi.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.productapi.dto.ProductRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ================= CREATE PRODUCT =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateProduct() throws Exception {

        ProductRequestDTO request = new ProductRequestDTO();
        request.setProductName("Laptop");

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productName").value("Laptop"));
    }

    // ================= GET PRODUCT =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldGetProductById() throws Exception {

        // First create product
        ProductRequestDTO request = new ProductRequestDTO();
        request.setProductName("Mobile");

        String response = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        // Then fetch it
        mockMvc.perform(get("/api/v1/products/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Mobile"));
    }

    // ================= DELETE PRODUCT =================

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteProduct() throws Exception {

        ProductRequestDTO request = new ProductRequestDTO();
        request.setProductName("Tablet");

        String response = mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/v1/products/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/products/" + id))
                .andExpect(status().isNotFound());
    }
}