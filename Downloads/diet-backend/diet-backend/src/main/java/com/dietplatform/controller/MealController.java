package com.dietplatform.controller;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.service.CategoryService;
import com.dietplatform.service.MealService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Read-only endpoints for any logged-in user (admin screens reuse them too). */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;
    private final CategoryService categoryService;

    @GetMapping("/meals")
    public List<MealResponse> meals(@RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) Boolean veg,
                                    @RequestParam(required = false) String search) {
        return mealService.list(categoryId, veg, search);
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return categoryService.list();
    }
}
