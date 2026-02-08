package org.codegym.springbootdemo.web;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.codegym.springbootdemo.model.dto.CreateOrderDto;
import org.codegym.springbootdemo.model.dto.OrderInfoDto;
import org.codegym.springbootdemo.model.dto.OrderItemDto;
import org.codegym.springbootdemo.model.entity.Product;
import org.codegym.springbootdemo.model.entity.User;
import org.codegym.springbootdemo.repository.OrderRepository;
import org.codegym.springbootdemo.repository.ProductRepository;
import org.codegym.springbootdemo.repository.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OrderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void setupUsers(@Autowired UserRepository userRepository, @Autowired ProductRepository productRepository) {
        userRepository.deleteAll();
        productRepository.deleteAll();

        Product product = new Product();
        product.setName("Test Product1");
        product.setPrice(BigDecimal.valueOf(99));
        product.setQuantity(100);
        productRepository.save(product);

        Product product2 = new Product();
        product2.setName("Test Product2");
        product2.setPrice(BigDecimal.valueOf(99));
        product2.setQuantity(100);
        productRepository.save(product2);


        User user = new User();
        user.setEmail("mail@gmail.com");
        user.setFirstName("John");
        user.setLastName("Doe");
        userRepository.save(user);
    }

    @BeforeEach
    void setup() {
        orderRepository.deleteAll();
    }

    @Test
    void createOrderShouldPersistOrderAndReturn201() throws Exception {
        CreateOrderDto orderDto = createOrderDto();

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(orderDto.getUserId()))
                .andExpect(jsonPath("$.items[0].productId").value(orderDto.getItems().get(0).getProductId()))
                .andExpect(jsonPath("$.items[0].quantity").value(orderDto.getItems().get(0).getQuantity()))
                .andExpect(jsonPath("$.items[1].productId").value(orderDto.getItems().get(1).getProductId()))
                .andExpect(jsonPath("$.items[1].quantity").value(orderDto.getItems().get(1).getQuantity()));
    }

    private CreateOrderDto createOrderDto() {
        CreateOrderDto createOrderDto = new CreateOrderDto();
        createOrderDto.setUserId(1L);
        createOrderDto.setItems(List.of(
                new OrderItemDto(1L, 2),
                new OrderItemDto(2L, 1)
        ));
        return createOrderDto;
    }

}
