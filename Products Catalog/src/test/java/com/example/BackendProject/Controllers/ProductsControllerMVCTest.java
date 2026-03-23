package com.example.BackendProject.Controllers;

import com.example.BackendProject.dtos.ProductsDto;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.services.IProductsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductsControllerMVCTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IProductsService productsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testGetAllProducts_RunSuccessfully() throws Exception {
        mockMvc.perform(get("/products")).andExpect(status().isOk());
    }

    @Test
    public void testGetAllProducts_ReceiveProductList() throws Exception {
        Products products1 = new Products();
        products1.setId(1L);
        products1.setName("Product 1");
        products1.setPrice(20.33);
        Products products2 = new Products();
        products2.setId(2L);
        products2.setName("Product 2");
        List<Products> productsList = new ArrayList<>();
        productsList.add(products1);
        productsList.add(products2);
        when(productsService.getProducts()).thenReturn(productsList);
        mockMvc.perform(get("/products"))
                .andExpect(content().string(objectMapper.writeValueAsString(productsList)))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].length()").value(3))
                .andExpect(jsonPath("$[1].name").value("Product 2"));
    }

    @Test
    public void testCreateProduct_RunSuccessfully() throws Exception {
        Products products = new Products();
        products.setId(1L);
        products.setName("Product 1");
        ProductsDto productsDto = new ProductsDto();
        productsDto.setId(1L);
        productsDto.setName("Product 1");

        when(productsService.createProduct(any(Products.class))).thenReturn(products);

        mockMvc.perform(post("/products").content(objectMapper.writeValueAsString(productsDto))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(objectMapper.writeValueAsString(productsDto)))
                .andExpect(jsonPath("$.id").value(products.getId()))
                .andExpect(jsonPath("$.length()").value(3));
    }
}
