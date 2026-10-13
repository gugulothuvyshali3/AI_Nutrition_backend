package com.nutrismart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "foods")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Food name is required")
    @Column(nullable = false)
    private String foodName;

    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    @Column(nullable = false)
    private Double price;

    @NotNull(message = "Calories are required")
    @Min(value = 0, message = "Calories cannot be negative")
    @Column(nullable = false)
    private Double calories;

    @NotNull(message = "Protein is required")
    @Min(value = 0, message = "Protein cannot be negative")
    @Column(nullable = false)
    private Double protein;

    private Double carbohydrates = 0.0;

    private Double fat = 0.0;

    private Double servingSize = 100.0;

    private String servingUnit = "g";

    private String nutritionSource = "Verified Nutrition Database";

    private String category = "Vegetarian"; // Vegetarian, Non-Vegetarian, Vegan

    private String mealType = "Any"; // Breakfast, Lunch, Dinner, Snack, Any

    @Column(length = 1000)
    private String imageUrl;

    public Food() {}

    public Food(String foodName, Double price, Double calories, Double protein, Double carbohydrates, Double fat, String category, String mealType, String imageUrl) {
        this.foodName = foodName;
        this.price = price;
        this.calories = calories;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
        this.fat = fat;
        this.category = category;
        this.mealType = mealType;
        this.imageUrl = imageUrl;
        this.servingSize = 100.0;
        this.servingUnit = "g";
        this.nutritionSource = "Verified Nutrition Database";
    }

    public Food(String foodName, Double price, Double calories, Double protein, Double carbohydrates, Double fat, Double servingSize, String servingUnit, String nutritionSource, String category, String mealType, String imageUrl) {
        this.foodName = foodName;
        this.price = price;
        this.calories = calories;
        this.protein = protein;
        this.carbohydrates = carbohydrates;
        this.fat = fat;
        this.servingSize = servingSize != null ? servingSize : 100.0;
        this.servingUnit = servingUnit != null ? servingUnit : "g";
        this.nutritionSource = nutritionSource != null ? nutritionSource : "Verified Nutrition Database";
        this.category = category;
        this.mealType = mealType;
        this.imageUrl = imageUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Double getCalories() { return calories; }
    public void setCalories(Double calories) { this.calories = calories; }

    public Double getProtein() { return protein; }
    public void setProtein(Double protein) { this.protein = protein; }

    public Double getCarbohydrates() { return carbohydrates; }
    public void setCarbohydrates(Double carbohydrates) { this.carbohydrates = carbohydrates; }

    public Double getFat() { return fat; }
    public void setFat(Double fat) { this.fat = fat; }

    public Double getServingSize() { return servingSize; }
    public void setServingSize(Double servingSize) { this.servingSize = servingSize; }

    public String getServingUnit() { return servingUnit; }
    public void setServingUnit(String servingUnit) { this.servingUnit = servingUnit; }

    public String getNutritionSource() { return nutritionSource; }
    public void setNutritionSource(String nutritionSource) { this.nutritionSource = nutritionSource; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
