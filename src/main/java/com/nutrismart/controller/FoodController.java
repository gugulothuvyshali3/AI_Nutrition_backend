package com.nutrismart.controller;

import com.nutrismart.model.Food;
import com.nutrismart.repository.FoodRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/foods")
@CrossOrigin(originPatterns = "*")
public class FoodController {

    private final FoodRepository foodRepository;

    public FoodController(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    @GetMapping
    public List<Food> getFoods(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double maxPrice) {

        if ((query != null && !query.isBlank()) || (category != null && !category.equalsIgnoreCase("All")) || maxPrice != null) {
            return foodRepository.filterFoods(
                    query != null ? query.trim() : null,
                    category != null ? category.trim() : null,
                    maxPrice
            );
        }
        return foodRepository.findAll();
    }

    @GetMapping("/search")
    public List<Food> searchByName(@RequestParam(required = false, defaultValue = "") String name) {
        if (name.isBlank()) {
            return foodRepository.findAll();
        }
        return foodRepository.findByFoodNameContainingIgnoreCase(name.trim());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Food> getFoodById(@PathVariable Long id) {
        return foodRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<?> addFood(@Valid @RequestBody Food food) {
        try {
            if (food.getFoodName() == null || food.getFoodName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Food name is required");
            }
            if (food.getPrice() == null || food.getPrice() < 0) {
                return ResponseEntity.badRequest().body("Valid non-negative price is required");
            }
            if (food.getCalories() == null || food.getCalories() < 0) {
                return ResponseEntity.badRequest().body("Valid non-negative calories are required");
            }
            if (food.getProtein() == null || food.getProtein() < 0) {
                return ResponseEntity.badRequest().body("Valid non-negative protein is required");
            }

            food.setFoodName(food.getFoodName().trim());
            if (food.getCategory() == null || food.getCategory().isBlank()) {
                food.setCategory("Vegetarian");
            }
            if (food.getServingSize() == null || food.getServingSize() <= 0) {
                food.setServingSize(100.0);
            }
            if (food.getServingUnit() == null || food.getServingUnit().isBlank()) {
                food.setServingUnit("g");
            }
            if (food.getNutritionSource() == null || food.getNutritionSource().isBlank()) {
                food.setNutritionSource("Verified Nutrition Database");
            }

            if (food.getImageUrl() == null || food.getImageUrl().isBlank()) {
                food.setImageUrl("https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80");
            }

            Food saved = foodRepository.save(food);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to save food: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFood(@PathVariable Long id, @Valid @RequestBody Food updated) {
        return foodRepository.findById(id)
                .map(existing -> {
                    existing.setFoodName(updated.getFoodName().trim());
                    existing.setPrice(updated.getPrice());
                    existing.setCalories(updated.getCalories());
                    existing.setProtein(updated.getProtein());
                    existing.setCarbohydrates(updated.getCarbohydrates() != null ? updated.getCarbohydrates() : 0.0);
                    existing.setFat(updated.getFat() != null ? updated.getFat() : 0.0);
                    if (updated.getServingSize() != null && updated.getServingSize() > 0) {
                        existing.setServingSize(updated.getServingSize());
                    }
                    if (updated.getServingUnit() != null && !updated.getServingUnit().isBlank()) {
                        existing.setServingUnit(updated.getServingUnit());
                    }
                    if (updated.getNutritionSource() != null && !updated.getNutritionSource().isBlank()) {
                        existing.setNutritionSource(updated.getNutritionSource());
                    }
                    if (updated.getCategory() != null && !updated.getCategory().isBlank()) {
                        existing.setCategory(updated.getCategory());
                    }
                    if (updated.getMealType() != null && !updated.getMealType().isBlank()) {
                        existing.setMealType(updated.getMealType());
                    }
                    if (updated.getImageUrl() != null && !updated.getImageUrl().isBlank()) {
                        existing.setImageUrl(updated.getImageUrl());
                    }
                    return ResponseEntity.ok(foodRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFood(@PathVariable Long id) {
        if (!foodRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        foodRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Food removed successfully"));
    }
}
