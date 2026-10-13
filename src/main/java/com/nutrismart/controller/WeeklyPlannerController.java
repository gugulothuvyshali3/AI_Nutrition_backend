package com.nutrismart.controller;

import com.nutrismart.model.DailyPlan;
import com.nutrismart.model.Food;
import com.nutrismart.model.PlannedMeal;
import com.nutrismart.model.WeeklyPlan;
import com.nutrismart.service.WeeklyPlannerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/weekly-planner")
@CrossOrigin(originPatterns = "*")
public class WeeklyPlannerController {

    private final WeeklyPlannerService weeklyPlannerService;

    public WeeklyPlannerController(WeeklyPlannerService weeklyPlannerService) {
        this.weeklyPlannerService = weeklyPlannerService;
    }

    @PostMapping("/{studentId}/generate")
    public ResponseEntity<?> generateWeeklyPlan(@PathVariable Long studentId) {
        try {
            WeeklyPlan plan = weeklyPlannerService.generateWeeklyPlan(studentId);
            return ResponseEntity.status(HttpStatus.CREATED).body(plan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error creating weekly plan: " + e.getMessage()));
        }
    }

    @GetMapping("/{studentId}")
    public ResponseEntity<?> getWeeklyPlan(@PathVariable Long studentId) {
        return weeklyPlannerService.getWeeklyPlanForStudent(studentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/meals/{mealId}/toggle-complete")
    public ResponseEntity<?> toggleMealComplete(@PathVariable Long mealId) {
        try {
            PlannedMeal meal = weeklyPlannerService.toggleMealCompletion(mealId);
            return ResponseEntity.ok(meal);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{studentId}/regenerate-day")
    public ResponseEntity<?> regenerateDay(
            @PathVariable Long studentId,
            @RequestParam String dayOfWeek) {
        try {
            DailyPlan dailyPlan = weeklyPlannerService.regenerateDay(studentId, dayOfWeek);
            return ResponseEntity.ok(dailyPlan);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/meals/{mealId}/replace")
    public ResponseEntity<?> replaceMeal(
            @PathVariable Long mealId,
            @RequestBody Map<String, Long> payload) {
        Long newFoodId = payload.get("newFoodId");
        if (newFoodId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "newFoodId is required"));
        }
        try {
            PlannedMeal replaced = weeklyPlannerService.replaceMeal(mealId, newFoodId);
            return ResponseEntity.ok(replaced);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/meals/{mealId}/alternatives")
    public ResponseEntity<List<Food>> getMealAlternatives(@PathVariable Long mealId) {
        try {
            List<Food> alternatives = weeklyPlannerService.getAlternativesForMeal(mealId);
            return ResponseEntity.ok(alternatives);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
