package com.example.BackendProject.services;

import com.example.BackendProject.models.Products;

import java.util.List;

public interface IProductsService {
    List<Products> getProducts();

    Products getProductById(Long prodId);

    Products createProduct(Products products);

    Products updateProduct(Long prodId, Products products);

    Products getProductBasedOnUserScope(Long prodId, Long userId);
}
