package com.example.BackendProject.services;

import com.example.BackendProject.dtos.SortParam;
import com.example.BackendProject.dtos.SortType;
import com.example.BackendProject.models.Products;
import com.example.BackendProject.repositories.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class StorageSearchService implements ISearchService {

    @Autowired
    private ProductRepo productRepo;

    @Override

    public Page<Products> search(String query, Integer pageSize, Integer pageNumber, List<SortParam> sortParamList) {
        //Sort sort  = Sort.by("price").and(Sort.by("id").descending());
        Sort sort = null;
        if(!sortParamList.isEmpty()){
            if(sortParamList.getFirst().getSortType().equals(SortType.ASC)){
                sort = sort.by(sortParamList.getFirst().getSortCriteria());
            }
            else{
                sort = sort.by(sortParamList.getFirst().getSortCriteria()).descending();
            }
        }
        for(int i = 1; i<sortParamList.size();i++){
            if(sortParamList.get(i).getSortType().equals(SortType.ASC)){
                sort = sort.and(Sort.by(sortParamList.get(i).getSortCriteria()));
            }
            else{
                sort = sort.and(Sort.by(sortParamList.get(i).getSortCriteria()).descending());
            }

        }

        if(sort != null){
            return productRepo.findByName(query, PageRequest.of(pageNumber, pageSize, sort));
        }
        else{
            return productRepo.findByName(query, PageRequest.of(pageNumber, pageSize));
        }
    }
}
