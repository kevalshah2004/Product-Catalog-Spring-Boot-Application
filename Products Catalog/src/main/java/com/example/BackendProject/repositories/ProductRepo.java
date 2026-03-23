package com.example.BackendProject.repositories;

import com.example.BackendProject.models.Products;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepo extends JpaRepository<Products, Long> {

    Optional<Products> findById(Long productId);

    Products save(Products products);

    void deleteById(Long id);

    List<Products> findProductsByPriceBetween(double price, double price2);

    Page<Products> findByName(String name, Pageable pageable);
}
