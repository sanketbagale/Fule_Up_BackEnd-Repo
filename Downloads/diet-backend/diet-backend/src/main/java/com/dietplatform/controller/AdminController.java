package com.dietplatform.controller;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.service.CategoryService;
import com.dietplatform.service.MealService;
import com.dietplatform.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Everything under /api/admin requires ROLE_ADMIN (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MealService mealService;
    private final CategoryService categoryService;
    private final OrderService orderService;

    @PostMapping("/meals")
    public ResponseEntity<MealResponse> addMeal(@Valid @RequestBody MealRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mealService.create(req, auth.getName()));
    }

    @PutMapping("/meals/{id}")
    public MealResponse updateMeal(@PathVariable Long id, @Valid @RequestBody MealRequest req) {
        return mealService.update(id, req);
    }

    @DeleteMapping("/meals/{id}")
    public ResponseEntity<Void> deleteMeal(@PathVariable Long id) {
        mealService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> addCategory(@Valid @RequestBody CategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.create(req));
    }

    @GetMapping("/orders")
    public List<OrderResponse> allOrders() {
        return orderService.all();
    }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return orderService.updateStatus(id, req.status());
    }
}
