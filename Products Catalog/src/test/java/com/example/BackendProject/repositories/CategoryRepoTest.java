package com.example.BackendProject.repositories;

import com.example.BackendProject.models.Category;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest

class CategoryRepoTest {

    @Autowired
    private CategoryRepo categoryRepo;

    @Test
    @Transactional
    void testFetchTypes() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        categoryRepo.save(category);

        Optional<Category> result = categoryRepo.findById(1L);

        assertTrue(result.isPresent());
    }

}