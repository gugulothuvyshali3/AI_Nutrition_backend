package com.nutrismart.service;

import com.nutrismart.model.*;
import com.nutrismart.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final FoodRepository foodRepository;
    private final RecommendationRepository recommendationRepository;
    private final WeeklyPlanRepository weeklyPlanRepository;
    private final NutritionCalculator nutritionCalculator;

    public DashboardService(StudentRepository studentRepository,
                            FoodRepository foodRepository,
                            RecommendationRepository recommendationRepository,
                            WeeklyPlanRepository weeklyPlanRepository,
                            NutritionCalculator nutritionCalculator) {
        this.studentRepository = studentRepository;
        this.foodRepository = foodRepository;
        this.recommendationRepository = recommendationRepository;
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.nutritionCalculator = nutritionCalculator;
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        List<Student> students = studentRepository.findAll();
        List<Food> foods = foodRepository.findAll();
        List<Recommendation> recommendations = recommendationRepository.findAll();
        List<WeeklyPlan> weeklyPlans = weeklyPlanRepository.findAll();

        long totalStudents = students.size();
        long totalFoods = foods.size();
        long totalRecommendations = recommendations.size();
        long totalWeeklyPlans = weeklyPlans.size();

        stats.put("totalStudents", totalStudents);
        stats.put("totalFoods", totalFoods);
        stats.put("totalRecommendations", totalRecommendations);
        stats.put("totalWeeklyPlans", totalWeeklyPlans);

        // Food preference distribution
        Map<String, Long> foodPreferences = new LinkedHashMap<>();
        foodPreferences.put("Vegetarian", 0L);
        foodPreferences.put("Non-Vegetarian", 0L);
        foodPreferences.put("Vegan", 0L);

        for (Student s : students) {
            String pref = s.getFoodPreference();
            if (pref == null || pref.isBlank()) pref = "Vegetarian";
            foodPreferences.put(pref, foodPreferences.getOrDefault(pref, 0L) + 1);
        }
        stats.put("foodPreferences", foodPreferences);

        // Health goals distribution
        Map<String, Long> healthGoals = new LinkedHashMap<>();
        healthGoals.put("Healthy Eating", 0L);
        healthGoals.put("Weight Gain", 0L);
        healthGoals.put("Weight Loss", 0L);

        for (Student s : students) {
            String goal = s.getGoal();
            if (goal == null || goal.isBlank()) goal = "Healthy Eating";
            healthGoals.put(goal, healthGoals.getOrDefault(goal, 0L) + 1);
        }
        stats.put("healthGoals", healthGoals);

        // Budget distribution
        Map<String, Long> budgetDistribution = new LinkedHashMap<>();
        budgetDistribution.put("Under ₹100", 0L);
        budgetDistribution.put("₹100 - ₹200", 0L);
        budgetDistribution.put("₹200 - ₹300", 0L);
        budgetDistribution.put("Above ₹300", 0L);

        double totalBudget = 0.0;
        for (Student s : students) {
            Double b = s.getBudget();
            if (b == null) continue;
            totalBudget += b;
            if (b < 100) {
                budgetDistribution.put("Under ₹100", budgetDistribution.get("Under ₹100") + 1);
            } else if (b <= 200) {
                budgetDistribution.put("₹100 - ₹200", budgetDistribution.get("₹100 - ₹200") + 1);
            } else if (b <= 300) {
                budgetDistribution.put("₹200 - ₹300", budgetDistribution.get("₹200 - ₹300") + 1);
            } else {
                budgetDistribution.put("Above ₹300", budgetDistribution.get("Above ₹300") + 1);
            }
        }
        stats.put("budgetDistribution", budgetDistribution);

        double avgBudget = totalStudents > 0 ? Math.round((totalBudget / totalStudents) * 100.0) / 100.0 : 0.0;
        stats.put("averageBudget", avgBudget);

        // Food categories
        Map<String, Long> foodCategories = new LinkedHashMap<>();
        for (Food f : foods) {
            String cat = f.getCategory() != null ? f.getCategory() : "Vegetarian";
            foodCategories.put(cat, foodCategories.getOrDefault(cat, 0L) + 1);
        }
        stats.put("foodCategories", foodCategories);

        // Recent items
        stats.put("recentStudents", studentRepository.findAllByOrderByIdDesc().stream().limit(8).toList());
        stats.put("recentFoods", foods.stream().sorted(Comparator.comparing(Food::getId).reversed()).limit(6).toList());
        stats.put("recentRecommendations", recommendationRepository.findAllByOrderByIdDesc().stream().limit(5).toList());

        return stats;
    }

    public Map<String, Object> getStudentDashboard(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("student", student);

        // Global stats
        dashboard.put("totalStudents", studentRepository.count());
        dashboard.put("totalFoods", foodRepository.count());
        dashboard.put("totalSavedMealPlans", weeklyPlanRepository.count());

        // Target nutrition from calculator
        Map<String, Object> targets = nutritionCalculator.calculate(student);
        double targetCalories = ((Number) targets.getOrDefault("calories", 2000.0)).doubleValue();
        double targetProtein = ((Number) targets.getOrDefault("protein", 65.0)).doubleValue();
        double targetCarbs = Math.round(targetCalories * 0.50 / 4.0); // 50% from carbs (4 kcal/g)
        double targetFat = Math.round(targetCalories * 0.25 / 9.0);   // 25% from fat (9 kcal/g)

        dashboard.put("targetCalories", targetCalories);
        dashboard.put("targetProtein", targetProtein);
        dashboard.put("targetCarbohydrates", targetCarbs);
        dashboard.put("targetFat", targetFat);
        dashboard.put("dailyBudget", student.getBudget() != null ? student.getBudget() : 150.0);
        dashboard.put("healthGoal", student.getGoal());
        dashboard.put("foodPreference", student.getFoodPreference());

        // Retrieve current active weekly plan
        Optional<WeeklyPlan> optPlan = weeklyPlanRepository.findFirstByStudentIdOrderByIdDesc(studentId);
        List<Map<String, Object>> weeklyTrends = new ArrayList<>();
        List<PlannedMeal> todayMeals = new ArrayList<>();

        double consumedCalories = 0.0;
        double consumedProtein = 0.0;
        double consumedCarbs = 0.0;
        double consumedFat = 0.0;
        double plannedCalories = 0.0;
        double plannedCost = 0.0;

        if (optPlan.isPresent()) {
            WeeklyPlan plan = optPlan.get();
            dashboard.put("weeklyPlanId", plan.getId());

            // Determine today's day of week
            String currentDayName = LocalDate.now().getDayOfWeek().toString(); // e.g. TUESDAY
            currentDayName = currentDayName.substring(0, 1).toUpperCase() + currentDayName.substring(1).toLowerCase(); // Tuesday

            for (DailyPlan dp : plan.getDailyPlans()) {
                Map<String, Object> dayTrend = new LinkedHashMap<>();
                dayTrend.put("day", dp.getDayOfWeek());
                dayTrend.put("plannedCalories", dp.getTotalDayCalories());
                dayTrend.put("protein", dp.getTotalDayProtein());
                dayTrend.put("cost", dp.getTotalDayCost());

                double dayConsumedCals = 0.0;
                double dayConsumedProt = 0.0;
                for (PlannedMeal m : dp.getMeals()) {
                    if (Boolean.TRUE.equals(m.getCompleted())) {
                        dayConsumedCals += m.getCalories() != null ? m.getCalories() : 0.0;
                        dayConsumedProt += m.getProtein() != null ? m.getProtein() : 0.0;
                    }
                }
                dayTrend.put("consumedCalories", Math.round(dayConsumedCals * 10.0) / 10.0);
                dayTrend.put("consumedProtein", Math.round(dayConsumedProt * 10.0) / 10.0);
                weeklyTrends.add(dayTrend);

                // Check if this day matches today or default to first day
                if (dp.getDayOfWeek().equalsIgnoreCase(currentDayName) || todayMeals.isEmpty()) {
                    if (dp.getDayOfWeek().equalsIgnoreCase(currentDayName)) {
                        todayMeals = new ArrayList<>(dp.getMeals());
                        plannedCalories = dp.getTotalDayCalories();
                        plannedCost = dp.getTotalDayCost();
                    } else if (todayMeals.isEmpty()) {
                        todayMeals = new ArrayList<>(dp.getMeals());
                        plannedCalories = dp.getTotalDayCalories();
                        plannedCost = dp.getTotalDayCost();
                    }
                }
            }

            // Calculate today's consumed macros
            for (PlannedMeal pm : todayMeals) {
                if (Boolean.TRUE.equals(pm.getCompleted())) {
                    consumedCalories += pm.getCalories() != null ? pm.getCalories() : 0.0;
                    consumedProtein += pm.getProtein() != null ? pm.getProtein() : 0.0;
                    consumedCarbs += pm.getCarbohydrates() != null ? pm.getCarbohydrates() : 0.0;
                    consumedFat += pm.getFat() != null ? pm.getFat() : 0.0;
                }
            }
        } else {
            // Default weekly trends if no plan generated yet
            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
            for (String d : days) {
                weeklyTrends.add(Map.of(
                        "day", d,
                        "plannedCalories", targetCalories,
                        "consumedCalories", 0.0,
                        "protein", targetProtein,
                        "cost", student.getBudget() != null ? student.getBudget() : 150.0
                ));
            }
        }

        dashboard.put("todayMeals", todayMeals);
        dashboard.put("plannedCalories", Math.round(plannedCalories * 10.0) / 10.0);
        dashboard.put("plannedCost", Math.round(plannedCost * 100.0) / 100.0);
        dashboard.put("consumedCalories", Math.round(consumedCalories * 10.0) / 10.0);
        dashboard.put("consumedProtein", Math.round(consumedProtein * 10.0) / 10.0);
        dashboard.put("consumedCarbohydrates", Math.round(consumedCarbs * 10.0) / 10.0);
        dashboard.put("consumedFat", Math.round(consumedFat * 10.0) / 10.0);

        // Progress toward selected goal
        double calorieProgress = targetCalories > 0 ? Math.min(100.0, Math.round((consumedCalories / targetCalories) * 100.0)) : 0.0;
        double proteinProgress = targetProtein > 0 ? Math.min(100.0, Math.round((consumedProtein / targetProtein) * 100.0)) : 0.0;
        double overallGoalProgress = Math.round((calorieProgress * 0.6 + proteinProgress * 0.4));
        dashboard.put("goalProgressPercent", overallGoalProgress);

        dashboard.put("weeklyTrends", weeklyTrends);
        dashboard.put("recentFoods", foodRepository.findAll().stream()
                .sorted(Comparator.comparing(Food::getId).reversed())
                .limit(5)
                .toList());

        return dashboard;
    }
}
