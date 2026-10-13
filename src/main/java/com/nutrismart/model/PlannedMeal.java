package com.nutrismart.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "planned_meals")
public class PlannedMeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_plan_id", nullable = false)
    @JsonBackReference
    private DailyPlan dailyPlan;

    @Column(nullable = false)
    private String mealType; // BREAKFAST, LUNCH, DINNER, SNACKS

    @Column(nullable = false)
    private String foodName;

    private String portionSize; // e.g. "150g" or "2 rotis (70g)"

    private Double quantityGrams = 100.0;

    private Double calories = 0.0;

    private Double protein = 0.0;

    private Double carbohydrates = 0.0;

    private Double fat = 0.0;

    private Double estimatedCost = 0.0;

    private Boolean completed = false;

    private LocalDateTime completionTime;

    public PlannedMeal() {}

    public PlannedMeal(String mealType, String foodName, String portionSize, Double quantityGrams, Double calories, Double protein, Double carbohydrates, Double fat, Double estimatedCost) {
        this.mealType = mealType;
        this.foodName = foodName;
        this.portionSize = portionSize;
        this.quantityGrams = quantityGrams != null ? quantityGrams : 100.0;
        this.calories = calories;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
        this.fat = fat;
        this.estimatedCost = estimatedCost;
        this.completed = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public DailyPlan getDailyPlan() { return dailyPlan; }
    public void setDailyPlan(DailyPlan dailyPlan) { this.dailyPlan = dailyPlan; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getPortionSize() { return portionSize; }
    public void setPortionSize(String portionSize) { this.portionSize = portionSize; }

    public Double getQuantityGrams() { return quantityGrams; }
    public void setQuantityGrams(Double quantityGrams) { this.quantityGrams = quantityGrams; }

    public Double getCalories() { return calories; }
    public void setCalories(Double calories) { this.calories = calories; }

    public Double getProtein() { return protein; }
    public void setProtein(Double protein) { this.protein = protein; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }

    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }

    public Double getEstimatedCost() { return estimatedCost; }
    public void setEstimatedCost(Double estimatedCost) { this.estimatedCost = estimatedCost; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public LocalDateTime getCompletionTime() { return completionTime; }
    public void setCompletionTime(LocalDateTime completionTime) { this.completionTime = completionTime; }
}
