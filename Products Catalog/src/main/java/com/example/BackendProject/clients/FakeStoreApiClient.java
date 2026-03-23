package com.example.BackendProject.clients;

import com.example.BackendProject.dtos.FakeStoreProductsDto;
import com.example.BackendProject.models.Products;
import jakarta.annotation.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RequestCallback;
import org.springframework.web.client.ResponseExtractor;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component

public class FakeStoreApiClient {

    RestTemplate restTemplate = new RestTemplate();

    public FakeStoreProductsDto getProductById(Long prodId){
        ResponseEntity<FakeStoreProductsDto> fakeStoreProductsDto = requestForEntity("https://fakestoreapi.com/products/{prodId}", HttpMethod.GET, null, FakeStoreProductsDto.class, prodId);

        return validateResponse(fakeStoreProductsDto);
    }

    public List<FakeStoreProductsDto> getProducts(){
        ResponseEntity<FakeStoreProductsDto[]> response = restTemplate.getForEntity("https://fakestoreapi.com/products",  FakeStoreProductsDto[].class);
        assert response.getBody() != null;
        return new ArrayList<>(Arrays.asList(response.getBody()));
    }

    public FakeStoreProductsDto updateProduct(Long prodId, Products products){

        ResponseEntity<FakeStoreProductsDto> response = requestForEntity("https://fakestoreapi.com/products/{prodId}", HttpMethod.PUT, null, FakeStoreProductsDto.class, prodId);

        return validateResponse(response);
    }

    public <T> ResponseEntity<T> requestForEntity(String url, HttpMethod httpMethod, @Nullable Object request, Class<T> responseType, Object... uriVariables) {
        RestTemplate restTemplate = new RestTemplate();
        RequestCallback requestCallback = restTemplate.httpEntityCallback(request, responseType);
        ResponseExtractor<ResponseEntity<T>> responseExtractor = restTemplate.responseEntityExtractor(responseType);
        return restTemplate.execute(url, httpMethod, requestCallback, responseExtractor, uriVariables);
    }

    public FakeStoreProductsDto validateResponse(ResponseEntity<FakeStoreProductsDto> fakeStoreProductsDto){
        if(fakeStoreProductsDto.getBody()== null || fakeStoreProductsDto.getStatusCode().equals(HttpStatusCode.valueOf(500))){
            return null;
        }
        return fakeStoreProductsDto.getBody();
    }
}
