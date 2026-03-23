package com.example.BackendProject.dtos;

import com.example.BackendProject.models.BaseModel;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductsDto {
    private Long id;
    private String name;
    private String description;
    private String importUrl;
    private double price;
    private CategoryDto category;
}
