package com.dietplatform.service;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.entity.Category;
import com.dietplatform.entity.Meal;
import com.dietplatform.exception.ApiException;
import com.dietplatform.repository.CategoryRepository;
import com.dietplatform.repository.MealRepository;
import com.dietplatform.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MealService {

    private final MealRepository mealRepo;
    private final CategoryRepository categoryRepo;
    private final UserRepository userRepo;

    @Transactional(readOnly = true)
    public List<MealResponse> list(Long categoryId, Boolean veg, String search) {
        Specification<Meal> spec = (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            p.add(cb.isFalse(root.get("deleted")));
            if (categoryId != null) p.add(cb.equal(root.get("category").get("id"), categoryId));
            if (veg != null)        p.add(cb.equal(root.get("veg"), veg));
            if (search != null && !search.isBlank()) {
                p.add(cb.like(cb.lower(root.get("name")), "%" + search.trim().toLowerCase() + "%"));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
        return mealRepo.findAll(spec, Sort.by(Sort.Direction.DESC, "id"))
                .stream().map(MealResponse::from).toList();
    }

    @Transactional
    public MealResponse create(MealRequest r, String adminEmail) {
        Meal m = new Meal();
        apply(m, r);
        m.setCreatedBy(userRepo.findByEmail(adminEmail).orElse(null));
        return MealResponse.from(mealRepo.save(m));
    }

    @Transactional
    public MealResponse update(Long id, MealRequest r) {
        Meal m = mealRepo.findById(id)
                .filter(x -> !x.isDeleted())
                .orElseThrow(() -> ApiException.notFound("Meal not found"));
        apply(m, r);
        return MealResponse.from(m);
    }

    /** Soft delete, because old orders still reference this meal. */
    @Transactional
    public void delete(Long id) {
        Meal m = mealRepo.findById(id)
                .filter(x -> !x.isDeleted())
                .orElseThrow(() -> ApiException.notFound("Meal not found"));
        m.setDeleted(true);
        m.setStock(0);
    }

    private void apply(Meal m, MealRequest r) {
        Category c = categoryRepo.findById(r.categoryId())
                .orElseThrow(() -> ApiException.badRequest("Selected category does not exist"));
        m.setName(r.name().trim());
        m.setDescription(r.description());
        m.setCategory(c);
        m.setPrice(r.price());
        m.setCalories(r.calories());
        m.setProteinG(r.proteinG());
        m.setCarbsG(r.carbsG());
        m.setFatG(r.fatG());
        m.setImageUrl(r.imageUrl() == null || r.imageUrl().isBlank() ? null : r.imageUrl().trim());
        m.setVeg(r.veg());
        m.setStock(r.availableQty());
    }
}
