package com.example.BackendProject.repositories;

import com.example.BackendProject.models.ProductRecommendations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProductRecommendationRepo extends JpaRepository<ProductRecommendations, Long> {
}