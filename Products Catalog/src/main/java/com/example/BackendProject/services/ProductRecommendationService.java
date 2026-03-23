package com.example.BackendProject.services;

import com.example.BackendProject.clients.RecommendationClient;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.repositories.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;

@Service
public class ProductRecommendationService implements RecommendationService{

    @Autowired
    private final RecommendationClient recommendationClient;
    @Autowired
    private final ProductRepo productRepo;

    public ProductRecommendationService(RecommendationClient recommendationClient, ProductRepo productRepository) {
        this.recommendationClient = recommendationClient;
        this.productRepo = productRepository;
    }

    // "recommendations" is the cache name
    // key is the productId (e.g., recommendations::101)
    @Cacheable(value = "recommendations", key = "#productId")
    public List<Products> getRecommendations(Long productId) {
        System.out.println("Cache Miss! Calling ML-SERVICE for product: " + productId);

        List<Long> recommendedIds = recommendationClient.getRecommendations(productId);

        return productRepo.findAllById(recommendedIds);
    }

    @CacheEvict(value = "recommendations", key = "#product.id")
    public void updateProduct(Products product) {
        productRepo.save(product);
    }
}
