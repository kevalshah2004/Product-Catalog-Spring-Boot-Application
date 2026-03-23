package com.example.BackendProject.dtos;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter

public class FakeStoreProductsDto implements Serializable {
    Long id;
    String name;
    Double price;
    String description;
    String image;
    String category;
}
