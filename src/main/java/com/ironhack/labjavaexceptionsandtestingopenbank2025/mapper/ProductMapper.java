package com.ironhack.labjavaexceptionsandtestingopenbank2025.mapper;

import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.request.CreateProductRequest;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.CustomerResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductResponse;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.dto.response.ProductSummary;
import com.ironhack.labjavaexceptionsandtestingopenbank2025.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductMapper {

    private ProductMapper(){

    }

    public static Product toModel(CreateProductRequest request){
        Product product = new Product();
        product.setName(request.getName());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        return product;
    }

    public static ProductResponse toResponse(Product product){
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCategory(),
                product.getQuantity()
        );

    }

    public static ProductSummary toSummary(Product product){
        return new ProductSummary(
                product.getId(),
                product.getName()
        );
    }

    public static List<ProductSummary> toSummary(List<Product> products){
        List<ProductSummary> productSummaryList = new ArrayList<>();
        for (Product product : products) {
            productSummaryList.add(toSummary(product));
        }
        return productSummaryList;
    }
}
