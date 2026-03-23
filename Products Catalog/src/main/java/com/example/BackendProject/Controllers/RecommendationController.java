package com.example.BackendProject.Controllers;

import com.example.BackendProject.dtos.ProductsDto;
import com.example.BackendProject.models.ProductRecommendations;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.repositories.IProductRecommendationRepo;
import com.example.BackendProject.repositories.ProductRepo;
import com.example.BackendProject.services.ProductRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.BackendProject.Controllers.SearchController.getProductsDto;

@RestController
@RequestMapping("/products")
public class RecommendationController {


    @Autowired
    private IProductRecommendationRepo recommendationRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private ProductRecommendationService recommendationService;

    @GetMapping("/{prodId}/recommendations")
    public List<ProductsDto> getRecommendations(@PathVariable Long prodId) {
        // This calls the service -> which checks Redis -> which calls Python ML -> which returns IDs

        Optional<ProductRecommendations> rec = recommendationRepo.findById(prodId);

        if (rec.isEmpty()) {
            return new ArrayList<>(); // Return empty list if no recommendations yet
        }

        // 2. Split "1,6,8" into individual IDs
        String[] ids = rec.get().getRecommendedIds().split(",");
        List<Long> productIds = Arrays.stream(ids)
                .filter(s -> !s.isEmpty()) // Clean up empty strings
                .map(Long::valueOf)
                .collect(Collectors.toList());

        // 3. Fetch full product objects from the main products table
        List<Products> products =  productRepo.findAllById(productIds);
        List<ProductsDto> response = new ArrayList<>();
        for(Products products1 : products){
            response.add(from(products1));
        }
        return response;
    }

    private ProductsDto from(Products Products){
        return getProductsDto(Products);
    }
}

