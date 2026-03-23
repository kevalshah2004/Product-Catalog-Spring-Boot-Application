package com.example.BackendProject.Controllers;

import com.example.BackendProject.dtos.CategoryDto;
import com.example.BackendProject.dtos.ProductsDto;
import com.example.BackendProject.models.Category;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.services.IProductsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

import static com.example.BackendProject.Controllers.SearchController.getProductsDto;

@RestController
public class ProductController {

    @Autowired
   // @Qualifier("sps")
    private IProductsService productsService;

    @GetMapping("/products")
    public List<ProductsDto> getProducts(){
        List<Products> products = productsService.getProducts();
        List<ProductsDto> productsDtos = new ArrayList<>();
        if(products == null || products.isEmpty()){return null;}
        for(Products products1 : products){
            productsDtos.add(from(products1));
        }
        return productsDtos;
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductsDto> getProductById(@PathVariable("id") Long prodId) throws Exception {
        try{
            if(prodId <0) throw new IllegalArgumentException("Invalid product id");
            else if(prodId == 0) throw new IllegalArgumentException("Product id is zero");
            Products products = productsService.getProductById(prodId);
//        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
//        headers.add("Content-Type", "application/json");
            if(products == null){
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }
            ProductsDto productsDto = from(products);
            return new ResponseEntity<ProductsDto>(productsDto, HttpStatus.OK);
        }
        catch(IllegalArgumentException e){
            throw e;
        }
    }

    @PostMapping("/products")
    public ProductsDto createProduct(@RequestBody ProductsDto productsDto){
        Products products = productsService.createProduct(from(productsDto));
        return from(products);
    }

    @PutMapping ("/products/{id}")
    public ProductsDto updateProduct(@PathVariable Long id, @RequestBody ProductsDto productsDto){
        Products products = from(productsDto);
        Products response = productsService.updateProduct(id, products);
        return from(response);
    }

    @GetMapping("/products/{prodId}/{userId}")
    public ProductsDto getProductDetailsBasedOnUserScope(@PathVariable Long prodId, @PathVariable Long userId){
        Products products = productsService.getProductBasedOnUserScope(prodId, userId);
        
        return from(products);
    }

    private ProductsDto from(Products Products){
        return getProductsDto(Products);
    }

    private Products from(ProductsDto productsDto){
        Products products = new Products();
        products.setId(productsDto.getId());
        products.setName(productsDto.getName());
        products.setPrice(productsDto.getPrice());
        products.setImportUrl(productsDto.getImportUrl());
        if(productsDto.getCategory()!=null){
            Category category = new Category();
            category.setId(productsDto.getCategory().getId());
            category.setName(productsDto.getCategory().getName());
            category.setDescription(productsDto.getCategory().getDescription());
            products.setCategory(category);
        }
        return products;
    }
}
