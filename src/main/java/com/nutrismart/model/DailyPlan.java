package com.nutrismart.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "daily_plans")
public class DailyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "weekly_plan_id", nullable = false)
    @JsonBackReference
    private WeeklyPlan weeklyPlan;

    @Column(nullable = false)
    private String dayOfWeek; // Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday

    private Integer dayOrder = 1;

    private Double totalDayCalories = 0.0;

    private Double totalDayProtein = 0.0;

    private Double totalDayCarbs = 0.0;

    private Double totalDayFat = 0.0;

    private Double totalDayCost = 0.0;

    private Boolean budgetExceeded = false;

    @OneToMany(mappedBy = "dailyPlan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @OrderBy("id ASC")
    private List<PlannedMeal> meals = new ArrayList<>();

    public DailyPlan() {}

    public DailyPlan(String dayOfWeek, Integer dayOrder) {
        this.dayOfWeek = dayOfWeek;
        this.dayOrder = dayOrder;
    }

    public void addMeal(PlannedMeal meal) {
        meals.add(meal);
        meal.setDailyPlan(this);
    }

    public void recalculateTotals(Double dailyBudget) {
        this.totalDayCalories = 0.0;
        this.totalDayProtein = 0.0;
        this.totalDayCarbs = 0.0;
        this.totalDayFat = 0.0;
        this.totalDayCost = 0.0;

        for (PlannedMeal m : meals) {
            this.totalDayCalories += m.getCalories() != null ? m.getCalories() : 0.0;
            this.totalDayProtein += m.getProtein() != null ? m.getProtein() : 0.0;
            this.totalDayCarbs += m.getCarbohydrates() != null ? m.getCarbohydrates() : 0.0;
            this.totalDayFat += m.getFat() != null ? m.getFat() : 0.0;
            this.totalDayCost += m.getEstimatedCost() != null ? m.getEstimatedCost() : 0.0;
        }

        this.totalDayCalories = Math.round(this.totalDayCalories * 10.0) / 10.0;
        this.totalDayProtein = Math.round(this.totalDayProtein * 10.0) / 10.0;
        this.totalDayCarbs = Math.round(this.totalDayCarbs * 10.0) / 10.0;
        this.totalDayFat = Math.round(this.totalDayFat * 10.0) / 10.0;
        this.totalDayCost = Math.round(this.totalDayCost * 100.0) / 100.0;

        if (dailyBudget != null && dailyBudget > 0) {
            this.budgetExceeded = this.totalDayCost > dailyBudget;
        } else {
            this.budgetExceeded = false;
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WeeklyPlan getWeeklyPlan() { return weeklyPlan; }
    public void setWeeklyPlan(WeeklyPlan weeklyPlan) { this.weeklyPlan = weeklyPlan; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public Integer getDayOrder() { return dayOrder; }
    public void setDayOrder(Integer dayOrder) { this.dayOrder = dayOrder; }

    public Double getTotalDayCalories() { return totalDayCalories; }
    public void setTotalDayCalories(Double totalDayCalories) { this.totalDayCalories = totalDayCalories; }

    public Double getTotalDayProtein() { return totalDayProtein; }
    public void setTotalDayProtein(Double totalDayProtein) { this.totalDayProtein = totalDayProtein; }

    public Double getTotalDayCarbs() { return totalDayCarbs; }
    public void setTotalDayCarbs(Double totalDayCarbs) { this.totalDayCarbs = totalDayCarbs; }

    public Double getTotalDayFat() { return totalDayFat; }
    public void setTotalDayFat(Double totalDayFat) { this.totalDayFat = totalDayFat; }

    public Double getTotalDayCost() { return totalDayCost; }
    public void setTotalDayCost(Double totalDayCost) { this.totalDayCost = totalDayCost; }

    public Boolean getBudgetExceeded() { return budgetExceeded; }
    public void setBudgetExceeded(Boolean budgetExceeded) { this.budgetExceeded = budgetExceeded; }

    public List<PlannedMeal> getMeals() { return meals; }
    public void setMeals(List<PlannedMeal> meals) { this.meals = meals; }
}
