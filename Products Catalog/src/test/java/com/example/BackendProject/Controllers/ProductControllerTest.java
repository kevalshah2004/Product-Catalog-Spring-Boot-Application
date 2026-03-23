package com.example.BackendProject.Controllers;

import com.example.BackendProject.dtos.ProductsDto;
import com.example.BackendProject.models.Category;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.services.IProductsService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class ProductControllerTest {

    @Autowired
    private ProductController productController;
    @MockBean
    private IProductsService productsService;

    @Captor
    private ArgumentCaptor<Long> isCaptor;

    @Test
    public void testGetProductById_withValidId_runSuccessfully() throws Exception {
        Long prodId = 2L;
        Products products = new Products();
        products.setId(prodId);
        products.setName("test");
        when(productsService.getProductById(prodId)).thenReturn(products);
        ResponseEntity<ProductsDto> responseEntity = productController.getProductById(prodId);
        assertNotNull(responseEntity);
        assertNotNull(responseEntity.getBody());
        assertEquals(prodId, responseEntity.getBody().getId());
        assertEquals("test", responseEntity.getBody().getName());
        verify(productsService, times(1)).getProductById(prodId);
    }

    @Test
    public void testGetProductById_withZeroId_throwsIllegalArgumentException() throws Exception {

        Exception e = assertThrows(IllegalArgumentException.class, ()->productController.getProductById(0L));
        assertEquals("Product id is zero", e.getMessage());
    }

    @Test
    public void testGetProductById_WhenProductServiceThrowsException_ThrowSameException() throws Exception {
        when(productsService.getProductById(any(Long.class))).thenThrow(new RuntimeException("wrong"));
        assertThrows(RuntimeException.class, ()->productController.getProductById(101L));
    }

    @Test
    public void testEureka(){
        Products products = productsService.getProductBasedOnUserScope(1L, 1L);
        System.out.println(products.getName());
    }

    @Test
    public void testGetProductById_ProductServiceCalledWithCorrectArguments_RunSuccessfully() throws Exception {
        Long prodId = 2L;
        Products products = new Products();
        products.setId(prodId);
        products.setName("test");
        productController.getProductById(prodId);

        verify(productsService).getProductById(isCaptor.capture());
        assertEquals(prodId, isCaptor.getValue());
    }
}