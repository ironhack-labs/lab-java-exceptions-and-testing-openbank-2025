package com.example.demo.mapper;

import com.example.demo.dto.ProductDTO;
import com.example.demo.model.Product;
import org.springframework.stereotype.Component;

/**
 * Manual mapper between Product entity and ProductDTO.
 * Handles conversion in both directions.
 */
@Component
public class ProductMapper {

    /**
     * Converts a ProductDTO to a Product entity.
     *
     * @param dto The ProductDTO to convert.
     * @return A Product entity with values from the DTO.
     */
    public Product toEntity(ProductDTO dto) {
        return new Product(
                dto.getName(),
                dto.getPrice(),
                dto.getCategory(),
                dto.getQuantity()
        );
    }

    /**
     * Converts a Product entity to a ProductDTO.
     *
     * @param product The Product entity to convert.
     * @return A ProductDTO with values from the entity.
     */
    public ProductDTO toDTO(Product product) {
        return new ProductDTO(
                product.getName(),
                product.getPrice(),
                product.getCategory(),
                product.getQuantity()
        );
    }
}