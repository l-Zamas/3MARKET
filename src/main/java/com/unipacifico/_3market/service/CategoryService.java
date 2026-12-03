package com.unipacifico._3market.service;

import com.unipacifico._3market.dto.CategoryDto;
import com.unipacifico._3market.mapper.CategoryMapper;
import com.unipacifico._3market.model.Category;
import com.unipacifico._3market.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryDto> findAll() {
        return categoryRepository.findByOrderByNameAsc().stream()
                .map(CategoryMapper::toDto)
                .collect(Collectors.toList());
    }

    public CategoryDto findById(Long id) {
        return CategoryMapper.toDto(findEntityById(id));
    }

    public CategoryDto save(CategoryDto dto) {
        Category entity = CategoryMapper.toEntity(dto);
        return CategoryMapper.toDto(categoryRepository.save(entity));
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    // package-private: usado por ProductService para asociar categoría
    Category findEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + id));
    }
}

