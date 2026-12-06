package com.dietplatform.service;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.entity.Category;
import com.dietplatform.exception.ApiException;
import com.dietplatform.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepo;

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categoryRepo.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest r) {
        String name = r.name().trim();
        if (categoryRepo.existsByNameIgnoreCase(name)) {
            throw ApiException.conflict("Category already exists");
        }
        Category c = new Category();
        c.setName(name);
        c.setDescription(r.description());
        return toResponse(categoryRepo.save(c));
    }

    private CategoryResponse toResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getDescription());
    }
}
