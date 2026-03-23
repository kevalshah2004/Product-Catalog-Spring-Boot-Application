package com.example.BackendProject.services;

import com.example.BackendProject.dtos.SortParam;
import com.example.BackendProject.models.Products;
import jakarta.persistence.Entity;
import org.springframework.data.domain.Page;

import java.awt.print.Pageable;
import java.util.List;


public interface ISearchService {

    Page<Products> search(String query, Integer pageSize, Integer pageNumber, List<SortParam> sortParamList);
}
