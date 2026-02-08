package org.codegym.springbootdemo.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.codegym.springbootdemo.exception.ProductNotFoundException;
import org.codegym.springbootdemo.exception.UserNotFoundException;
import org.codegym.springbootdemo.model.dto.*;
import org.codegym.springbootdemo.model.entity.Product;
import org.codegym.springbootdemo.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createProductShouldReturn201WhenValidRequest() throws Exception {
        ProductDto productDto = createProductDto();
        when(productService.create(any(ProductDto.class))).thenReturn(productDto);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99));
        verify(productService).create(any(ProductDto.class));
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
    void updateProductShouldReturnUpdatedProductWhenProductExists() throws Exception {
        ProductDto productDto = createProductDto();
        when(productService.update(any(ProductDto.class), eq(1L))).thenReturn(productDto);

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99));
        verify(productService).update(any(ProductDto.class), eq(1L));
    }

    @Test
    void updateProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        ProductDto productDto = createProductDto();
        when(productService.update(any(ProductDto.class), eq(1L))).thenThrow(new UserNotFoundException("Product not found"));

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isNotFound());
        verify(productService).update(any(ProductDto.class), eq(1L));
    }

    @Test
    void updateProductShouldReturn400WhenValidationFails() throws Exception {
        ProductDto productDto = createProductDto();
        productDto.setPrice(BigDecimal.valueOf(-1));

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void patchProductShouldReturnPatchedProductWhenProductExists() throws Exception {
        PatchProductDto patchProductDto = new PatchProductDto();
        patchProductDto.setPrice(BigDecimal.valueOf(199));
        when(productService.patch(any(PatchProductDto.class), any(Long.class))).thenReturn(patchProductDto);

        mockMvc.perform(patch("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchProductDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(199));
        verify(productService).patch(any(PatchProductDto.class), any(Long.class));
    }

    @Test
    void patchProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        PatchProductDto patchProductDto = new PatchProductDto();
        patchProductDto.setPrice(BigDecimal.valueOf(199));
        when(productService.patch(any(PatchProductDto.class), any(Long.class))).thenThrow(new UserNotFoundException("Product not found"));

        mockMvc.perform(patch("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patchProductDto)))
                .andExpect(status().isNotFound());
        verify(productService).patch(any(PatchProductDto.class), any(Long.class));
    }

    @Test
    void deleteProductShouldReturn204WhenProductExists() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk());
        verify(productService).delete(1L);
    }

    @Test
    void deleteProductShouldReturn404WhenProductDoesNotExist() throws Exception {
        doThrow(new ProductNotFoundException("Product not found")).when(productService).delete(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNotFound());
        verify(productService).delete(1L);
    }

    @Test
    void findAllShouldReturnListOfProducts() throws Exception {
        GeneralProductInfoDto productInfoDto = new GeneralProductInfoDto();
        productInfoDto.setName("Test Product");
        productInfoDto.setPrice(BigDecimal.valueOf(99));
        when(productService.getProducts()).thenReturn(List.of(productInfoDto));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Product"))
                .andExpect(jsonPath("$[0].price").value(99));
        verify(productService).getProducts();
    }

    @Test
    void getByIdShouldReturnProductWhenProductExists() throws Exception {
        ProductInfoDto productInfoDto = new ProductInfoDto();
        productInfoDto.setName("Test Product");
        productInfoDto.setPrice(BigDecimal.valueOf(99));
        productInfoDto.setQuantity(10);
        when(productService.getProduct(1L)).thenReturn(productInfoDto);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99))
                .andExpect(jsonPath("$.quantity").value(10));
        verify(productService).getProduct(1L);
    }

    @Test
    void getByIdShouldReturn404WhenProductDoesNotExist() throws Exception {
        when(productService.getProduct(1L)).thenThrow(new ProductNotFoundException("Product not found"));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isNotFound());
        verify(productService).getProduct(1L);
    }

    private ProductDto createProductDto() {
        ProductDto productDto = new ProductDto();
        productDto.setName("Test Product");
        productDto.setPrice(BigDecimal.valueOf(99));
        productDto.setQuantity(10);
        return productDto;
    }
}
