package com.example.BackendProject.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Products extends BaseModel{
    private String name;
    private String description;
    private String importUrl;
    private double price;
    @ManyToOne(cascade = CascadeType.MERGE)
    private Category category;
    private Boolean isPrime;
}
