package com.nutrismart.service;

import com.nutrismart.model.*;
import com.nutrismart.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class WeeklyPlannerService {

    private final WeeklyPlanRepository weeklyPlanRepository;
    private final PlannedMealRepository plannedMealRepository;
    private final StudentRepository studentRepository;
    private final FoodRepository foodRepository;
    private final NutritionCalculator nutritionCalculator;
    private final Random random = new Random();

    private static final String[] DAYS_OF_WEEK = {
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    };

    public WeeklyPlannerService(WeeklyPlanRepository weeklyPlanRepository,
                                PlannedMealRepository plannedMealRepository,
                                StudentRepository studentRepository,
                                FoodRepository foodRepository,
                                NutritionCalculator nutritionCalculator) {
        this.weeklyPlanRepository = weeklyPlanRepository;
        this.plannedMealRepository = plannedMealRepository;
        this.studentRepository = studentRepository;
        this.foodRepository = foodRepository;
        this.nutritionCalculator = nutritionCalculator;
    }

    @Transactional
    public WeeklyPlan generateWeeklyPlan(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        List<Food> allFoods = foodRepository.findAll();
        if (allFoods.isEmpty()) {
            throw new IllegalStateException("Food database is empty. Please add foods first.");
        }

        List<Food> suitableFoods = filterFoodsForStudent(student, allFoods);
        if (suitableFoods.isEmpty()) {
            suitableFoods = allFoods;
        }

        // Pools for meal roles
        List<Food> breakfastPool = suitableFoods.stream()
                .filter(f -> "Breakfast".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());
        if (breakfastPool.isEmpty()) breakfastPool = suitableFoods;

        List<Food> lunchPool = suitableFoods.stream()
                .filter(f -> "Lunch".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());
        if (lunchPool.isEmpty()) lunchPool = suitableFoods;

        List<Food> dinnerPool = suitableFoods.stream()
                .filter(f -> "Dinner".equalsIgnoreCase(f.getMealType()) || "Lunch".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());
        if (dinnerPool.isEmpty()) dinnerPool = suitableFoods;

        List<Food> snackPool = suitableFoods.stream()
                .filter(f -> "Snack".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());
        if (snackPool.isEmpty()) snackPool = suitableFoods;

        // Archive previous active weekly plans for this student
        List<WeeklyPlan> existing = weeklyPlanRepository.findByStudentIdOrderByIdDesc(studentId);
        for (WeeklyPlan wp : existing) {
            wp.setStatus("Archived");
            weeklyPlanRepository.save(wp);
        }

        WeeklyPlan weeklyPlan = new WeeklyPlan(student);

        // Track meals used in consecutive days to avoid daily repetition
        Set<String> previousDayMeals = new HashSet<>();

        for (int i = 0; i < DAYS_OF_WEEK.length; i++) {
            String day = DAYS_OF_WEEK[i];
            DailyPlan dailyPlan = new DailyPlan(day, i + 1);

            // Select varied meals for each of Breakfast, Lunch, Dinner, Snacks
            Food bFood = pickDistinctFood(breakfastPool, previousDayMeals);
            Food lFood = pickDistinctFood(lunchPool, Set.of(bFood.getFoodName()));
            Food dFood = pickDistinctFood(dinnerPool, Set.of(bFood.getFoodName(), lFood.getFoodName()));
            Food sFood = pickDistinctFood(snackPool, Set.of(bFood.getFoodName(), lFood.getFoodName(), dFood.getFoodName()));

            dailyPlan.addMeal(createPlannedMeal("BREAKFAST", bFood));
            dailyPlan.addMeal(createPlannedMeal("LUNCH", lFood));
            dailyPlan.addMeal(createPlannedMeal("DINNER", dFood));
            dailyPlan.addMeal(createPlannedMeal("SNACKS", sFood));

            dailyPlan.recalculateTotals(student.getBudget());
            weeklyPlan.addDailyPlan(dailyPlan);

            // Update consecutive day tracker
            previousDayMeals = Set.of(bFood.getFoodName(), lFood.getFoodName(), dFood.getFoodName(), sFood.getFoodName());
        }

        weeklyPlan.recalculateTotals();
        return weeklyPlanRepository.save(weeklyPlan);
    }

    public Optional<WeeklyPlan> getWeeklyPlanForStudent(Long studentId) {
        return weeklyPlanRepository.findFirstByStudentIdOrderByIdDesc(studentId);
    }

    public Optional<WeeklyPlan> getWeeklyPlanById(Long planId) {
        return weeklyPlanRepository.findById(planId);
    }

    @Transactional
    public PlannedMeal toggleMealCompletion(Long mealId) {
        PlannedMeal meal = plannedMealRepository.findById(mealId)
                .orElseThrow(() -> new RuntimeException("Planned meal not found with ID: " + mealId));

        boolean nowCompleted = !Boolean.TRUE.equals(meal.getCompleted());
        meal.setCompleted(nowCompleted);
        meal.setCompletionTime(nowCompleted ? LocalDateTime.now() : null);

        return plannedMealRepository.save(meal);
    }

    @Transactional
    public DailyPlan regenerateDay(Long studentId, String dayOfWeek) {
        WeeklyPlan weeklyPlan = weeklyPlanRepository.findFirstByStudentIdOrderByIdDesc(studentId)
                .orElseThrow(() -> new RuntimeException("No active weekly plan found for student: " + studentId));

        DailyPlan dailyPlan = weeklyPlan.getDailyPlans().stream()
                .filter(dp -> dp.getDayOfWeek().equalsIgnoreCase(dayOfWeek))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Day not found in weekly plan: " + dayOfWeek));

        Student student = weeklyPlan.getStudent();
        List<Food> suitableFoods = filterFoodsForStudent(student, foodRepository.findAll());

        List<Food> bPool = filterByMealType(suitableFoods, "Breakfast");
        List<Food> lPool = filterByMealType(suitableFoods, "Lunch");
        List<Food> dPool = filterByMealType(suitableFoods, "Dinner");
        List<Food> sPool = filterByMealType(suitableFoods, "Snack");

        dailyPlan.getMeals().clear();

        Food b = pickDistinctFood(bPool, Collections.emptySet());
        Food l = pickDistinctFood(lPool, Set.of(b.getFoodName()));
        Food d = pickDistinctFood(dPool, Set.of(b.getFoodName(), l.getFoodName()));
        Food s = pickDistinctFood(sPool, Set.of(b.getFoodName(), l.getFoodName(), d.getFoodName()));

        dailyPlan.addMeal(createPlannedMeal("BREAKFAST", b));
        dailyPlan.addMeal(createPlannedMeal("LUNCH", l));
        dailyPlan.addMeal(createPlannedMeal("DINNER", d));
        dailyPlan.addMeal(createPlannedMeal("SNACKS", s));

        dailyPlan.recalculateTotals(student.getBudget());
        weeklyPlan.recalculateTotals();

        weeklyPlanRepository.save(weeklyPlan);
        return dailyPlan;
    }

    @Transactional
    public PlannedMeal replaceMeal(Long mealId, Long newFoodId) {
        PlannedMeal plannedMeal = plannedMealRepository.findById(mealId)
                .orElseThrow(() -> new RuntimeException("Planned meal not found with ID: " + mealId));

        Food newFood = foodRepository.findById(newFoodId)
                .orElseThrow(() -> new RuntimeException("Food not found with ID: " + newFoodId));

        plannedMeal.setFoodName(newFood.getFoodName());
        plannedMeal.setPortionSize(newFood.getServingSize() != null ? newFood.getServingSize() + newFood.getServingUnit() : "1 serving");
        plannedMeal.setQuantityGrams(newFood.getServingSize() != null ? newFood.getServingSize() : 100.0);
        plannedMeal.setCalories(newFood.getCalories());
        plannedMeal.setProtein(newFood.getProtein());
        plannedMeal.setCarbohydrates(newFood.getCarbohydrates());
        plannedMeal.setFat(newFood.getFat());
        plannedMeal.setEstimatedCost(newFood.getPrice());
        plannedMeal.setCompleted(false);
        plannedMeal.setCompletionTime(null);

        PlannedMeal saved = plannedMealRepository.save(plannedMeal);

        // Recalculate parent daily and weekly plan totals
        DailyPlan dailyPlan = plannedMeal.getDailyPlan();
        if (dailyPlan != null) {
            WeeklyPlan wp = dailyPlan.getWeeklyPlan();
            dailyPlan.recalculateTotals(wp != null && wp.getStudent() != null ? wp.getStudent().getBudget() : null);
            if (wp != null) {
                wp.recalculateTotals();
                weeklyPlanRepository.save(wp);
            }
        }

        return saved;
    }

    public List<Food> getAlternativesForMeal(Long mealId) {
        PlannedMeal meal = plannedMealRepository.findById(mealId)
                .orElseThrow(() -> new RuntimeException("Meal not found with ID: " + mealId));

        DailyPlan dp = meal.getDailyPlan();
        Student student = (dp != null && dp.getWeeklyPlan() != null) ? dp.getWeeklyPlan().getStudent() : null;

        List<Food> all = foodRepository.findAll();
        List<Food> suitable = student != null ? filterFoodsForStudent(student, all) : all;

        String role = meal.getMealType();
        return suitable.stream()
                .filter(f -> !f.getFoodName().equalsIgnoreCase(meal.getFoodName()))
                .filter(f -> "Any".equalsIgnoreCase(f.getMealType()) ||
                             f.getMealType().equalsIgnoreCase(role) ||
                             (role.equalsIgnoreCase("DINNER") && f.getMealType().equalsIgnoreCase("LUNCH")))
                .limit(10)
                .collect(Collectors.toList());
    }

    private PlannedMeal createPlannedMeal(String mealType, Food food) {
        String portion = (food.getServingSize() != null ? food.getServingSize().intValue() + food.getServingUnit() : "1 serving");
        return new PlannedMeal(
                mealType,
                food.getFoodName(),
                portion,
                food.getServingSize() != null ? food.getServingSize() : 100.0,
                food.getCalories(),
                food.getProtein(),
                food.getCarbohydrates(),
                food.getFat(),
                food.getPrice()
        );
    }

    private Food pickDistinctFood(List<Food> pool, Set<String> avoidNames) {
        List<Food> filtered = pool.stream()
                .filter(f -> !avoidNames.contains(f.getFoodName()))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            return pool.get(random.nextInt(pool.size()));
        }
        return filtered.get(random.nextInt(filtered.size()));
    }

    private List<Food> filterByMealType(List<Food> foods, String type) {
        List<Food> matches = foods.stream()
                .filter(f -> f.getMealType().equalsIgnoreCase(type) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());
        return matches.isEmpty() ? foods : matches;
    }

    private List<Food> filterFoodsForStudent(Student student, List<Food> foods) {
        String preference = student.getFoodPreference() != null ? student.getFoodPreference().trim().toLowerCase() : "vegetarian";
        String allergies = student.getAllergies() != null ? student.getAllergies().toLowerCase() : "";

        return foods.stream().filter(f -> {
            String cat = f.getCategory() != null ? f.getCategory().toLowerCase() : "vegetarian";
            String fname = f.getFoodName().toLowerCase();

            // Strict Vegan check
            if ("vegan".equals(preference)) {
                if (!"vegan".equals(cat)) return false;
                if (containsAny(fname, "egg", "milk", "curd", "paneer", "cheese", "butter", "ghee", "chicken", "fish", "meat", "honey")) {
                    return false;
                }
            } else if ("vegetarian".equals(preference)) {
                if ("non-vegetarian".equals(cat)) return false;
                if (containsAny(fname, "chicken", "fish", "meat", "egg", "mutton", "prawn")) {
                    return false;
                }
            }

            // Allergy check
            if (!allergies.isEmpty() && !"none".equals(allergies)) {
                for (String allergen : allergies.split("[,;]")) {
                    String clean = allergen.trim();
                    if (!clean.isEmpty() && fname.contains(clean)) {
                        return false;
                    }
                }
            }

            return true;
        }).collect(Collectors.toList());
    }

    private boolean containsAny(String text, String... words) {
        for (String w : words) {
            if (text.contains(w)) return true;
        }
        return false;
    }
}
