package com.tech.ecommerce;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tech.ecommerce.api.OrderController;
import com.tech.ecommerce.api.OrderItemDTO;
import com.tech.ecommerce.api.OrderRequestDTO;
import com.tech.ecommerce.core.Product;
import com.tech.ecommerce.repository.ProductRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Use @SpringBootTest to load the full application context.
@SpringBootTest(classes = EcommerceApplication.class)
// @Transactional will automatically roll back any database changes after each test method.
@Transactional
@AutoConfigureMockMvc
public class OrderControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    private Long testProductId;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();

        Product product = new Product();
        product.setName("Test Product");
        product.setStockQuantity(10);  // Adjust for InsufficientStock test
        product.setPrice(new BigDecimal("120.00"));  // For Success test calculation
        product = productRepository.saveAndFlush(product);
        testProductId = product.getId();
    }




    @Test
    void testCreateOrder_Success() throws Exception {
        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(1L);
        orderRequest.setPaymentMethod("valid");
        orderRequest.setOrderItems(Arrays.asList(new OrderItemDTO(testProductId, 10, new BigDecimal("120.00")))); // 10 * 120 = 1200

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(1200.0));
    }

    @Test
    void testCreateOrder_InsufficientStock() throws Exception {
        OrderRequestDTO orderRequest = new OrderRequestDTO();
        orderRequest.setCustomerId(1L);
        orderRequest.setPaymentMethod("valid");
        orderRequest.setOrderItems(Arrays.asList(new OrderItemDTO(testProductId, 100, new BigDecimal("120.00")))); // request more than stock (10)

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderRequest)))
                .andExpect(status().isBadRequest());
    }

}
