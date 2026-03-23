package com.example.BackendProject.models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "product_recommendations")
@Getter
@Setter
public class ProductRecommendations {
    @Id
    private Long productId;
    private String recommendedIds; // This stores the "1,6,8" string
}