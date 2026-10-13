package com.nutrismart.model;

import jakarta.persistence.*;

@Entity
@Table(name = "nutrition_reference")
public class NutritionReference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String foodName;

    @Column(length = 500)
    private String aliases; // e.g. "roti, chapati, whole wheat roti"

    private Double caloriesPer100g;

    private Double proteinPer100g;

    private Double carbohydratesPer100g;

    private Double fatPer100g;

    private Double defaultPrice; // estimated average price in INR

    private Double defaultServingGrams; // e.g. 150g for rice, 50g for egg (1 egg), etc.

    private String category; // Vegetarian, Non-Vegetarian, Vegan

    private String standardUnit; // "g", "piece", "cup", "bowl"

    private String source = "ICMR-NIN & USDA Verified Database";

    public NutritionReference() {}

    public NutritionReference(String foodName, String aliases, Double caloriesPer100g, Double proteinPer100g, Double carbohydratesPer100g, Double fatPer100g, Double defaultPrice, Double defaultServingGrams, String category, String standardUnit, String source) {
        this.foodName = foodName;
        this.aliases = aliases;
        this.caloriesPer100g = caloriesPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbohydratesPer100g = carbohydratesPer100g;
        this.fatPer100g = fatPer100g;
        this.defaultPrice = defaultPrice;
        this.defaultServingGrams = defaultServingGrams;
        this.category = category;
        this.standardUnit = standardUnit;
        this.source = source != null ? source : "ICMR-NIN & USDA Verified Database";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getAliases() { return aliases; }
    public void setAliases(String aliases) { this.aliases = aliases; }

    public Double getCaloriesPer100g() { return caloriesPer100g; }
    public void setCaloriesPer100g(Double caloriesPer100g) { this.caloriesPer100g = caloriesPer100g; }

    public Double getProteinPer100g() { return proteinPer100g; }
    public void setProteinPer100g(Double proteinPer100g) { this.proteinPer100g = proteinPer100g; }

    public Double getCarbohydratesPer100g() { return carbohydratesPer100g; }
    public void setCarbohydratesPer100g(Double carbohydratesPer100g) { this.carbohydratesPer100g = carbohydratesPer100g; }

    public Double getFatPer100g() { return fatPer100g; }
    public void setFatPer100g(Double fatPer100g) { this.fatPer100g = fatPer100g; }

    public Double getDefaultPrice() { return defaultPrice; }
    public void setDefaultPrice(Double defaultPrice) { this.defaultPrice = defaultPrice; }

    public Double getDefaultServingGrams() { return defaultServingGrams; }
    public void setDefaultServingGrams(Double defaultServingGrams) { this.defaultServingGrams = defaultServingGrams; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStandardUnit() { return standardUnit; }
    public void setStandardUnit(String standardUnit) { this.standardUnit = standardUnit; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
