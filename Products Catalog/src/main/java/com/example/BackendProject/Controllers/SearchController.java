package com.example.BackendProject.Controllers;

import com.example.BackendProject.dtos.CategoryDto;
import com.example.BackendProject.dtos.ProductsDto;
import com.example.BackendProject.dtos.SearchDto;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.services.ISearchService;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private ISearchService searchService;

    @PostMapping
    public Page<ProductsDto> searchProducts(@RequestBody SearchDto searchDto) {

        Page<Products> products = searchService.search(
                searchDto.getQuery(),
                searchDto.getPageSize(),
                searchDto.getPageNumber(),
                searchDto.getSortParamList()
        );

        return products.map(this::from);
    }

    private ProductsDto from(Products Products){
        return getProductsDto(Products);
    }

    @NonNull
    static ProductsDto getProductsDto(Products Products) {
        ProductsDto productsDto = new ProductsDto();
        productsDto.setId(Products.getId());
        productsDto.setName(Products.getName());
        productsDto.setPrice(Products.getPrice());
        productsDto.setImportUrl(Products.getImportUrl());
        if(productsDto.getCategory()!=null){
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(Products.getCategory().getId());
            categoryDto.setName(Products.getCategory().getName());
            categoryDto.setDescription(Products.getCategory().getDescription());
            productsDto.setCategory(categoryDto);
        }
        return productsDto;
    }
}
