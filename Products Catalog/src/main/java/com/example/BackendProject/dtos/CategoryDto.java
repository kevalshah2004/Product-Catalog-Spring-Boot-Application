package com.example.BackendProject.dtos;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class CategoryDto {
    private Long id;
    private String name;
    private String description;
    private ProductsDto products;
}
