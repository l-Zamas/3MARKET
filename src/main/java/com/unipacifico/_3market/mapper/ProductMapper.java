package com.unipacifico._3market.mapper;

import com.unipacifico._3market.dto.ProductDto;
import com.unipacifico._3market.model.Category;
import com.unipacifico._3market.model.Product;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public static ProductDto toDto(Product product) {
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .active(product.isActive())
                .build();
    }

    public static List<ProductDto> toDtoList(List<Product> products) {
        return products.stream().map(ProductMapper::toDto).collect(Collectors.toList());
    }

    public static Product toEntity(ProductDto dto, Category category) {
        return Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .stock(dto.getStock())
                .imageUrl(dto.getImageUrl())
                .imageUrl(dto.getImageUrl())
                .category(category)
                .active(dto.isActive())
                .build();
    }


    public static void updateEntity(Product product, ProductDto dto, Category category) {
        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setImageUrl(dto.getImageUrl());
        product.setCategory(category);
        product.setActive(dto.isActive());
    }
}
