package com.example.BackendProject.repositories;

import com.example.BackendProject.models.Category;
import com.example.BackendProject.models.Products;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest

class ProductRepoTest {

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    public void addTestProductInAwsDb() {
        Category mobileCategory = new Category();
        mobileCategory.setName("Electronics");
        categoryRepo.save(mobileCategory);

        // 2. Add iPhone
        Products iphone = new Products();
        iphone.setName("iPhone 15 Pro");
        iphone.setPrice(999.0);
        iphone.setDescription("Premium Apple smartphone with Titanium design, A17 Pro chip, and advanced triple camera system.");
        iphone.setCategory(mobileCategory);
        productRepo.save(iphone);

        // 3. Add a similar Android Phone
        Products samsung = new Products();
        samsung.setName("Samsung Galaxy S24");
        samsung.setPrice(899.0);
        samsung.setDescription("High-performance Android smartphone featuring a dynamic AMOLED screen and AI-powered camera features.");
        samsung.setCategory(mobileCategory);
        productRepo.save(samsung);

        // 4. Add a non-similar product (to test the ML's accuracy)
        Category kitchenCategory = new Category();
        kitchenCategory.setName("Appliances");
        categoryRepo.save(kitchenCategory);

        Products kettle = new Products();
        kettle.setName("Electric Kettle");
        kettle.setPrice(40.0);
        kettle.setDescription("Stainless steel fast-boiling water kettle for kitchen use with auto shut-off feature.");
        kettle.setCategory(kitchenCategory);
        productRepo.save(kettle);
    }

    @Test
    public void triggerMLForExistingProducts() {
        List<Products> allProducts = productRepo.findAll();
        for (Products p : allProducts) {
            // This pushes every existing ID to RabbitMQ
            rabbitTemplate.convertAndSend("", "product.updates", p.getId().toString());
            System.out.println("🔄 Triggered ML sync for: " + p.getName());
        }
    }

    @Test
    @Transactional
    public void testJpaMethods(){

        List<Products> products = productRepo.findProductsByPriceBetween(9999, 2750000);
        System.out.println(products.size());

    }
}