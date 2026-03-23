package com.example.BackendProject.services;

import com.example.BackendProject.config.RabbitMQConfig;
import com.example.BackendProject.dtos.UserDto;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.repositories.ProductRepo;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Primary
@Service("sps")
public class StorageProductsService implements IProductsService{

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Override
    public List<Products> getProducts() {
        return List.of();
    }

    @Override
    public Products getProductById(Long prodId) {
        Optional<Products> products = productRepo.findById(prodId);
        return products.orElse(null);
    }

    @Override
    public Products createProduct(Products products) {
        if (products == null) {
            System.out.println("ERROR: Received null product object from controller!");
            return null;
        }

        // 1. Save to MySQL
        Products savedProduct = productRepo.save(products);

        // 2. Add a check before sending to RabbitMQ
        if (savedProduct != null && savedProduct.getId() != null) {
            try {
                // Send to the default exchange (""), targeting the queue name
                rabbitTemplate.convertAndSend("", "product.updates", savedProduct.getId().toString());
                System.out.println("🚀 Sent to RabbitMQ: " + savedProduct.getId());
            } catch (Exception e) {
                System.out.println("❌ Send Failed: " + e.getMessage());
            }
        }

        return savedProduct;
    }

    @Override
    public Products updateProduct(Long prodId, Products products) {
        return null;
    }

    @Override
    public Products getProductBasedOnUserScope(Long productId, Long userId) {
        Optional<Products> optionalProduct = productRepo.findById(productId);
        if(optionalProduct.isEmpty()) return null;

        //RestTemplate restTemplate = new RestTemplate();
        UserDto userDto = restTemplate
                .getForEntity("http://userservice/users/{userId}", UserDto.class,userId).getBody();

        if(userDto != null) {
            System.out.println(userDto.getEmail());
            return optionalProduct.get();
        }
        return null;
    }
}
