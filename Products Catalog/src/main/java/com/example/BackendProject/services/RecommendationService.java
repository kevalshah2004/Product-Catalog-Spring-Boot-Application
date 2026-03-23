package com.example.BackendProject.services;

import com.example.BackendProject.models.Products;

import java.util.List;

public interface RecommendationService {
    public List<Products> getRecommendations(Long productId);

    public void updateProduct(Products product);
}
