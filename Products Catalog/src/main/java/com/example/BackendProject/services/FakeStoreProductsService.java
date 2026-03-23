package com.example.BackendProject.services;

import com.example.BackendProject.clients.FakeStoreApiClient;
import com.example.BackendProject.dtos.FakeStoreProductsDto;
import com.example.BackendProject.models.Category;
import com.example.BackendProject.models.Products;
import jakarta.annotation.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service("fks")
public class FakeStoreProductsService implements IProductsService {

    @Autowired
    private FakeStoreApiClient  fakeStoreApiClient;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public List<Products> getProducts(){

        List<FakeStoreProductsDto> fakeStoreProductsDtos = fakeStoreApiClient.getProducts();
        List<Products> products = new ArrayList<>();
        for(FakeStoreProductsDto productsDto : fakeStoreProductsDtos){
            products.add(from(productsDto));
        }
        return products;
    }

    @Override
    public Products getProductById(Long prodId){

        FakeStoreProductsDto fakeStoreProductsDto = null;
        fakeStoreProductsDto =
                (FakeStoreProductsDto) redisTemplate.opsForHash().get("_products_", prodId);
        if(fakeStoreProductsDto == null){
            fakeStoreProductsDto = fakeStoreApiClient.getProductById(prodId);
            System.out.println("Not found in redis");
            redisTemplate.opsForHash().put("_products_", prodId, fakeStoreProductsDto);
        }
        else System.out.println("Found in redis");

        return from(fakeStoreProductsDto);
    }

    @Override
    public Products createProduct(Products products){
        return null;
    }

    @Override
    public Products updateProduct(Long prodId, Products products){
        return from(fakeStoreApiClient.updateProduct(prodId, products));
    }

    @Override
    public Products getProductBasedOnUserScope(Long prodId, Long userId) {
        return null;
    }

    public <T> ResponseEntity<T> requestForEntity(String url, HttpMethod httpMethod, @Nullable Object request, Class<T> responseType, Object... uriVariables) {
        RestTemplate restTemplate = new RestTemplate();
        RequestCallback requestCallback = restTemplate.httpEntityCallback(request, responseType);
        ResponseExtractor<ResponseEntity<T>> responseExtractor = restTemplate.responseEntityExtractor(responseType);
        return restTemplate.execute(url, httpMethod, requestCallback, responseExtractor, uriVariables);
    }



    private Products from(FakeStoreProductsDto fakeStoreProductsDto){
        Products products = new Products();
        products.setId(fakeStoreProductsDto.getId());
        products.setName(fakeStoreProductsDto.getName());
        products.setPrice(fakeStoreProductsDto.getPrice());
        products.setDescription(fakeStoreProductsDto.getDescription());
        products.setImportUrl(fakeStoreProductsDto.getImage());
        Category category = new Category();
        category.setName(fakeStoreProductsDto.getCategory());
        products.setCategory(category);
        return products;
    }

    private FakeStoreProductsDto from(Products products){
        FakeStoreProductsDto fakeStoreProductsDto = new FakeStoreProductsDto();
        fakeStoreProductsDto.setId(products.getId());
        fakeStoreProductsDto.setName(products.getName());
        fakeStoreProductsDto.setPrice(products.getPrice());
        fakeStoreProductsDto.setDescription(products.getDescription());
        fakeStoreProductsDto.setImage(products.getImportUrl());
        if(products.getCategory() != null){
            fakeStoreProductsDto.setCategory(products.getCategory().getName());
        }
        return fakeStoreProductsDto;
    }
}
