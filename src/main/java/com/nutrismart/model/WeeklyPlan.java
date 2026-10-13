package com.nutrismart.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "weekly_plans")
public class WeeklyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    private LocalDate startDate;

    private Double totalWeeklyCalories = 0.0;

    private Double totalWeeklyCost = 0.0;

    private Double averageDailyCalories = 0.0;

    private Double averageDailyProtein = 0.0;

    private String status = "Active";

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "weeklyPlan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    @OrderBy("dayOrder ASC")
    private List<DailyPlan> dailyPlans = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        this.updatedAt = LocalDateTime.now();
        if (this.startDate == null) {
            this.startDate = LocalDate.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public WeeklyPlan() {}

    public WeeklyPlan(Student student) {
        this.student = student;
        this.startDate = LocalDate.now();
    }

    public void addDailyPlan(DailyPlan plan) {
        dailyPlans.add(plan);
        plan.setWeeklyPlan(this);
    }

    public void recalculateTotals() {
        this.totalWeeklyCalories = 0.0;
        this.totalWeeklyCost = 0.0;
        double totalProtein = 0.0;

        for (DailyPlan dp : dailyPlans) {
            dp.recalculateTotals(student != null ? student.getBudget() : null);
            this.totalWeeklyCalories += dp.getTotalDayCalories();
            this.totalWeeklyCost += dp.getTotalDayCost();
            totalProtein += dp.getTotalDayProtein();
        }

        int count = Math.max(1, dailyPlans.size());
        this.totalWeeklyCalories = Math.round(this.totalWeeklyCalories * 10.0) / 10.0;
        this.totalWeeklyCost = Math.round(this.totalWeeklyCost * 100.0) / 100.0;
        this.averageDailyCalories = Math.round((this.totalWeeklyCalories / count) * 10.0) / 10.0;
        this.averageDailyProtein = Math.round((totalProtein / count) * 10.0) / 10.0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public Double getTotalWeeklyCalories() { return totalWeeklyCalories; }
    public void setTotalWeeklyCalories(Double totalWeeklyCalories) { this.totalWeeklyCalories = totalWeeklyCalories; }

    public Double getTotalWeeklyCost() { return totalWeeklyCost; }
    public void setTotalWeeklyCost(Double totalWeeklyCost) { this.totalWeeklyCost = totalWeeklyCost; }

    public Double getAverageDailyCalories() { return averageDailyCalories; }
    public void setAverageDailyCalories(Double averageDailyCalories) { this.averageDailyCalories = averageDailyCalories; }

    public Double getAverageDailyProtein() { return averageDailyProtein; }
    public void setAverageDailyProtein(Double averageDailyProtein) { this.averageDailyProtein = averageDailyProtein; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<DailyPlan> getDailyPlans() { return dailyPlans; }
    public void setDailyPlans(List<DailyPlan> dailyPlans) { this.dailyPlans = dailyPlans; }
}
