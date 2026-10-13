package com.nutrismart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Student name is required")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Age is required")
    @Min(value = 1, message = "Age must be at least 1")
    @Column(nullable = false)
    private Integer age;

    private String gender = "Other";

    private Double height;

    private Double weight;

    private String activityLevel = "Moderate";

    @NotBlank(message = "Health goal is required")
    @Column(nullable = false)
    private String goal = "Healthy Eating";

    @NotNull(message = "Daily budget is required")
    @Min(value = 1, message = "Budget must be at least 1")
    @Column(nullable = false)
    private Double budget;

    @NotBlank(message = "Food preference is required")
    @Column(nullable = false)
    private String foodPreference = "Vegetarian";

    @Column(length = 2000)
    private String availableFoods;

    @Column(length = 1000)
    private String allergies;

    @Column(length = 1000)
    private String healthCondition;

    @Column(length = 1000)
    private String nutritionDetails;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }

    public String getGoal() { return goal; }
    public void setGoal(String goal) { this.goal = goal; }

    public Double getBudget() { return budget; }
    public void setBudget(Double budget) { this.budget = budget; }

    public String getFoodPreference() { return foodPreference; }
    public void setFoodPreference(String foodPreference) { this.foodPreference = foodPreference; }

    public String getAvailableFoods() { return availableFoods; }
    public void setAvailableFoods(String availableFoods) { this.availableFoods = availableFoods; }

    public String getAllergies() { return allergies; }
    public void setAllergies(String allergies) { this.allergies = allergies; }

    public String getHealthCondition() { return healthCondition; }
    public void setHealthCondition(String healthCondition) { this.healthCondition = healthCondition; }

    public String getNutritionDetails() { return nutritionDetails; }
    public void setNutritionDetails(String nutritionDetails) { this.nutritionDetails = nutritionDetails; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
