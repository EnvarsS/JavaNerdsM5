package org.codegym.springbootdemo.web;

import org.codegym.springbootdemo.model.dto.PatchProductDto;
import org.codegym.springbootdemo.model.dto.ProductDto;
import org.codegym.springbootdemo.model.entity.Product;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import org.codegym.springbootdemo.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ProductControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
    }

    @Test
    void createProductShouldPersistProductAndReturn201() throws Exception {
        ProductDto productDto = createProductDto();

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99));
    }
    @Test
    void createProductShouldReturn400WhenValidationFails() throws Exception {
        ProductDto productDto = createProductDto();
        productDto.setPrice(BigDecimal.valueOf(-1));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProductShouldUpdateProductAndReturn200() throws Exception {
        Product savedProduct = productRepository.save(createProduct());
        ProductDto productDto = createProductDto();
        productDto.setPrice(BigDecimal.valueOf(199));

        mockMvc.perform(put("/api/products/{id}", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(199));
    }

    @Test
    void updateProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        ProductDto productDto = createProductDto();

        mockMvc.perform(put("/api/products/{id}", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateProductShouldReturn400WhenValidationFails() throws Exception {
        Product savedProduct = productRepository.save(createProduct());
        ProductDto productDto = createProductDto();
        productDto.setPrice(BigDecimal.valueOf(-1));

        mockMvc.perform(put("/api/products/{id}", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchProductShouldUpdateProductPartiallyAndReturn200() throws Exception {
        Product savedProduct = productRepository.save(createProduct());
        PatchProductDto patchProductDto = new PatchProductDto();
        patchProductDto.setName("New name");
        patchProductDto.setPrice(BigDecimal.valueOf(149));

        mockMvc.perform(patch("/api/products/{id}", savedProduct.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchProductDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New name"))
                .andExpect(jsonPath("$.price").value(149));
    }

    @Test
    void patchProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        PatchProductDto patchProductDto = new PatchProductDto();
        patchProductDto.setName("New name");

        mockMvc.perform(patch("/api/products/{id}", 999)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchProductDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProductShouldRemoveProductAndReturn204() throws Exception {
        Product savedProduct = productRepository.save(createProduct());

        mockMvc.perform(delete("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isOk());

        assertThat(productRepository.findById(savedProduct.getId())).isEmpty();
    }

    @Test
    void deleteProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/products/{id}", 999))
                .andExpect(status().isNotFound());
    }

    @Test
    void findAllShouldReturnListOfProductsAndReturn200() throws Exception{
        productRepository.save(createProduct());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$.[0].name").value("Test Product"))
                .andExpect(jsonPath("$.[0].price").value(99));
    }

    @Test
    void getByIdShouldReturnProductAndReturn200() throws Exception {
        Product savedProduct = productRepository.save(createProduct());

        mockMvc.perform(get("/api/products/{id}", savedProduct.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99));
    }

    @Test
    void getByIdShouldReturn404WhenProductDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/products/{id}", 999))
                .andExpect(status().isNotFound());
    }

    private ProductDto createProductDto() {
        ProductDto productDto = new ProductDto();
        productDto.setName("Test Product");
        productDto.setPrice(BigDecimal.valueOf(99));
        productDto.setQuantity(10);
        return productDto;
    }
    private Product createProduct() {
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(99));
        product.setQuantity(10);
        return product;
    }
}
