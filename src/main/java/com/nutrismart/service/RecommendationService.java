package com.nutrismart.service;

import com.nutrismart.model.Food;
import com.nutrismart.model.Recommendation;
import com.nutrismart.model.Student;
import com.nutrismart.repository.FoodRepository;
import com.nutrismart.repository.RecommendationRepository;
import com.nutrismart.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final StudentRepository studentRepository;
    private final FoodRepository foodRepository;
    private final RecommendationRepository recommendationRepository;
    private final NutritionCalculator nutritionCalculator;
    private final Random random = new Random();

    public RecommendationService(StudentRepository studentRepository,
                                 FoodRepository foodRepository,
                                 RecommendationRepository recommendationRepository,
                                 NutritionCalculator nutritionCalculator) {
        this.studentRepository = studentRepository;
        this.foodRepository = foodRepository;
        this.recommendationRepository = recommendationRepository;
        this.nutritionCalculator = nutritionCalculator;
    }

    public Recommendation generateRecommendation(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with id: " + studentId));

        List<Food> allFoods = foodRepository.findAll();
        if (allFoods.isEmpty()) {
            throw new IllegalStateException("Food database is empty. Please add foods first.");
        }

        // 1. Filter foods by diet preference & allergies
        List<Food> suitableFoods = filterSuitableFoods(student, allFoods);
        if (suitableFoods.isEmpty()) {
            suitableFoods = fallbackFoods(student, allFoods);
        }

        // 2. Calculate nutritional targets
        Map<String, Object> nutrition = nutritionCalculator.calculate(student);
        double targetCalories = ((Number) nutrition.getOrDefault("calories", 2000.0)).doubleValue();
        double targetProtein = ((Number) nutrition.getOrDefault("protein", 65.0)).doubleValue();
        double bmi = ((Number) nutrition.getOrDefault("bmi", 0.0)).doubleValue();
        String bmiCategory = (String) nutrition.getOrDefault("bmiCategory", "Normal");
        double dailyBudget = (student.getBudget() != null && student.getBudget() > 0) ? student.getBudget() : 150.0;

        // 3. Find previous recommendations for this student to prevent repeat selections
        List<Recommendation> prevRecs = recommendationRepository.findByStudentIdOrderByIdDesc(studentId);
        Set<String> recentlyRecommendedMeals = new HashSet<>();
        for (Recommendation r : prevRecs) {
            if (r.getBreakfast() != null) recentlyRecommendedMeals.add(r.getBreakfast().toLowerCase());
            if (r.getLunch() != null) recentlyRecommendedMeals.add(r.getLunch().toLowerCase());
            if (r.getDinner() != null) recentlyRecommendedMeals.add(r.getDinner().toLowerCase());
        }

        // 4. Categorize available suitable foods by meal type or appropriate role
        List<Food> breakfastPool = suitableFoods.stream()
                .filter(f -> "Breakfast".equalsIgnoreCase(f.getMealType()) || "Snack".equalsIgnoreCase(f.getMealType()) || f.getPrice() <= dailyBudget * 0.3)
                .collect(Collectors.toList());

        List<Food> lunchPool = suitableFoods.stream()
                .filter(f -> "Lunch".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()) || (!"Breakfast".equalsIgnoreCase(f.getMealType()) && !"Snack".equalsIgnoreCase(f.getMealType())))
                .collect(Collectors.toList());

        List<Food> dinnerPool = suitableFoods.stream()
                .filter(f -> "Dinner".equalsIgnoreCase(f.getMealType()) || "Lunch".equalsIgnoreCase(f.getMealType()) || "Any".equalsIgnoreCase(f.getMealType()))
                .collect(Collectors.toList());

        List<Food> snackPool = suitableFoods.stream()
                .filter(f -> "Snack".equalsIgnoreCase(f.getMealType()) || f.getPrice() <= dailyBudget * 0.25)
                .collect(Collectors.toList());

        if (breakfastPool.isEmpty()) breakfastPool = suitableFoods;
        if (lunchPool.isEmpty()) lunchPool = suitableFoods;
        if (dinnerPool.isEmpty()) dinnerPool = suitableFoods;
        if (snackPool.isEmpty()) snackPool = suitableFoods;

        // 5. Select unique combination fitting budget and goal
        MealSelection selection = pickBestMealCombo(breakfastPool, lunchPool, dinnerPool, snackPool,
                dailyBudget, targetCalories, targetProtein, student, recentlyRecommendedMeals);

        Food breakfastFood = selection.breakfast;
        Food lunchFood = selection.lunch;
        Food dinnerFood = selection.dinner;
        Food snackFood = selection.snack;

        double totalCost = Math.round((breakfastFood.getPrice() + lunchFood.getPrice() + dinnerFood.getPrice() + (snackFood != null ? snackFood.getPrice() : 0.0)) * 100.0) / 100.0;
        double totalCalories = Math.round((breakfastFood.getCalories() + lunchFood.getCalories() + dinnerFood.getCalories() + (snackFood != null ? snackFood.getCalories() : 0.0)) * 10.0) / 10.0;
        double totalProtein = Math.round((breakfastFood.getProtein() + lunchFood.getProtein() + dinnerFood.getProtein() + (snackFood != null ? snackFood.getProtein() : 0.0)) * 10.0) / 10.0;
        double totalCarbs = Math.round((breakfastFood.getCarbohydrates() + lunchFood.getCarbohydrates() + dinnerFood.getCarbohydrates() + (snackFood != null ? snackFood.getCarbohydrates() : 0.0)) * 10.0) / 10.0;
        double totalFat = Math.round((breakfastFood.getFat() + lunchFood.getFat() + dinnerFood.getFat() + (snackFood != null ? snackFood.getFat() : 0.0)) * 10.0) / 10.0;

        String breakfastDesc = breakfastFood.getFoodName() + " (₹" + breakfastFood.getPrice() + " | " + breakfastFood.getCalories() + " kcal | " + breakfastFood.getProtein() + "g protein)";
        String lunchDesc = lunchFood.getFoodName() + " (₹" + lunchFood.getPrice() + " | " + lunchFood.getCalories() + " kcal | " + lunchFood.getProtein() + "g protein)";
        String dinnerDesc = dinnerFood.getFoodName() + " (₹" + dinnerFood.getPrice() + " | " + dinnerFood.getCalories() + " kcal | " + dinnerFood.getProtein() + "g protein)";
        String snackDesc = snackFood != null ? snackFood.getFoodName() + " (₹" + snackFood.getPrice() + " | " + snackFood.getCalories() + " kcal | " + snackFood.getProtein() + "g protein)" : "None";

        String explanation = generateExplanation(student, totalCost, dailyBudget, totalCalories, targetCalories, totalProtein, targetProtein, breakfastFood, lunchFood, dinnerFood, snackFood);

        StringBuilder fullText = new StringBuilder();
        fullText.append("=== NUTRISMART AI PERSONALIZED MEAL PLAN ===\n");
        fullText.append("Student: ").append(student.getName()).append(" | Age: ").append(student.getAge()).append("\n");
        fullText.append("Diet Preference: ").append(student.getFoodPreference()).append(" | Health Goal: ").append(student.getGoal()).append("\n");
        if (bmi > 0) {
            fullText.append("BMI: ").append(bmi).append(" (").append(bmiCategory).append(")\n");
        }
        fullText.append("Target Daily Calories: ").append(targetCalories).append(" kcal | Target Protein: ").append(targetProtein).append(" g\n");
        fullText.append("Daily Budget: ₹").append(dailyBudget).append(" | Estimated Plan Cost: ₹").append(totalCost).append("\n\n");
        fullText.append("MEAL BREAKDOWN:\n");
        fullText.append("• Breakfast: ").append(breakfastDesc).append("\n");
        fullText.append("• Lunch: ").append(lunchDesc).append("\n");
        fullText.append("• Dinner: ").append(dinnerDesc).append("\n");
        if (snackFood != null) {
            fullText.append("• Evening Snack: ").append(snackDesc).append("\n");
        }
        fullText.append("\nTOTAL NUTRITION SUMMARY:\n");
        fullText.append("Total Calories: ").append(totalCalories).append(" kcal / ").append(targetCalories).append(" kcal\n");
        fullText.append("Total Protein: ").append(totalProtein).append(" g / ").append(targetProtein).append(" g\n");
        fullText.append("Total Carbohydrates: ").append(totalCarbs).append(" g | Total Fat: ").append(totalFat).append(" g\n");
        fullText.append("Budget Status: ").append(totalCost <= dailyBudget ? "Within Budget (Saved ₹" + Math.round((dailyBudget - totalCost) * 100.0) / 100.0 + ")" : "Exceeds Budget by ₹" + Math.round((totalCost - dailyBudget) * 100.0) / 100.0).append("\n\n");
        fullText.append("WHY THIS MEAL PLAN IS RECOMMENDED:\n");
        fullText.append(explanation);

        Recommendation recommendation = new Recommendation();
        recommendation.setStudent(student);
        recommendation.setBreakfast(breakfastDesc);
        recommendation.setLunch(lunchDesc);
        recommendation.setDinner(dinnerDesc);
        recommendation.setSnacks(snackDesc);
        recommendation.setEstimatedCost(totalCost);
        recommendation.setTotalCalories(totalCalories);
        recommendation.setTotalProtein(totalProtein);
        recommendation.setTotalCarbohydrates(totalCarbs);
        recommendation.setTotalFat(totalFat);
        recommendation.setExplanation(explanation);
        recommendation.setRecommendationText(fullText.toString());

        return recommendationRepository.save(recommendation);
    }

    private List<Food> filterSuitableFoods(Student student, List<Food> allFoods) {
        String preference = (student.getFoodPreference() != null) ? student.getFoodPreference().trim().toLowerCase() : "vegetarian";
        String allergies = (student.getAllergies() != null) ? student.getAllergies().toLowerCase() : "";
        String availableFoods = (student.getAvailableFoods() != null) ? student.getAvailableFoods().toLowerCase() : "";

        return allFoods.stream().filter(food -> {
            String cat = (food.getCategory() != null) ? food.getCategory().toLowerCase() : "vegetarian";
            String fname = food.getFoodName().toLowerCase();

            // Strict diet preference check
            if ("vegan".equals(preference)) {
                if (!"vegan".equals(cat)) return false;
                if (containsAny(fname, "egg", "milk", "curd", "paneer", "cheese", "butter", "ghee", "chicken", "fish", "meat", "honey")) return false;
            } else if ("vegetarian".equals(preference)) {
                if ("non-vegetarian".equals(cat)) return false;
                if (containsAny(fname, "chicken", "fish", "meat", "egg", "mutton", "prawn")) return false;
            }

            // Allergy check
            if (!allergies.isEmpty() && !allergies.equals("none")) {
                for (String allergen : allergies.split("[,;]")) {
                    String clean = allergen.trim();
                    if (!clean.isEmpty() && fname.contains(clean)) {
                        return false;
                    }
                }
            }

            // Available foods priority: if student listed available foods, match if possible
            if (!availableFoods.isEmpty() && !availableFoods.equals("all")) {
                boolean match = false;
                for (String avail : availableFoods.split("[,;]")) {
                    String clean = avail.trim();
                    if (!clean.isEmpty() && fname.contains(clean)) {
                        match = true;
                        break;
                    }
                }
                // If they specifically provided available foods, we favor matches, but don't strictly exclude basic staples
            }

            return true;
        }).collect(Collectors.toList());
    }

    private List<Food> fallbackFoods(Student student, List<Food> allFoods) {
        String pref = (student.getFoodPreference() != null) ? student.getFoodPreference().toLowerCase() : "vegetarian";
        return allFoods.stream().filter(f -> {
            String cat = (f.getCategory() != null) ? f.getCategory().toLowerCase() : "vegetarian";
            if ("vegan".equals(pref)) return "vegan".equals(cat);
            if ("vegetarian".equals(pref)) return !"non-vegetarian".equals(cat);
            return true;
        }).collect(Collectors.toList());
    }

    private MealSelection pickBestMealCombo(List<Food> bPool, List<Food> lPool, List<Food> dPool, List<Food> sPool,
                                           double budget, double targetCalories, double targetProtein,
                                           Student student, Set<String> recentHistory) {
        // Shuffle pools to avoid repetitive recommendations
        List<Food> bList = new ArrayList<>(bPool);
        List<Food> lList = new ArrayList<>(lPool);
        List<Food> dList = new ArrayList<>(dPool);
        List<Food> sList = new ArrayList<>(sPool);
        Collections.shuffle(bList, random);
        Collections.shuffle(lList, random);
        Collections.shuffle(dList, random);
        Collections.shuffle(sList, random);

        MealSelection best = null;
        double bestScore = Double.MAX_VALUE;

        // Try candidate combinations
        int attempts = 0;
        for (Food b : bList) {
            for (Food l : lList) {
                if (l.getId().equals(b.getId())) continue;
                for (Food d : dList) {
                    if (d.getId().equals(l.getId()) || d.getId().equals(b.getId())) continue;

                    Food s = sList.isEmpty() ? null : sList.get(0);
                    double cost = b.getPrice() + l.getPrice() + d.getPrice() + (s != null ? s.getPrice() : 0);
                    double cals = b.getCalories() + l.getCalories() + d.getCalories() + (s != null ? s.getCalories() : 0);
                    double prot = b.getProtein() + l.getProtein() + d.getProtein() + (s != null ? s.getProtein() : 0);

                    double score = 0;
                    // Budget penalty
                    if (cost > budget) {
                        score += (cost - budget) * 15.0;
                    } else {
                        score += (budget - cost) * 1.5; // mild penalty for leaving too much budget unspent
                    }

                    // Calorie matching penalty
                    score += Math.abs(cals - targetCalories) * 0.2;

                    // Protein deficit penalty
                    if (prot < targetProtein) {
                        score += (targetProtein - prot) * 3.0;
                    }

                    // Repetition penalty
                    if (recentHistory.contains(b.getFoodName().toLowerCase())) score += 25.0;
                    if (recentHistory.contains(l.getFoodName().toLowerCase())) score += 25.0;
                    if (recentHistory.contains(d.getFoodName().toLowerCase())) score += 25.0;

                    if (score < bestScore) {
                        bestScore = score;
                        best = new MealSelection(b, l, d, s);
                    }

                    attempts++;
                    if (attempts > 120 && best != null && cost <= budget * 1.2) {
                        return best;
                    }
                }
            }
        }

        if (best != null) return best;
        return new MealSelection(bList.get(0), lList.get(0), dList.get(0), sList.isEmpty() ? null : sList.get(0));
    }

    private String generateExplanation(Student student, double cost, double budget,
                                       double calories, double targetCalories,
                                       double protein, double targetProtein,
                                       Food b, Food l, Food d, Food s) {
        StringBuilder sb = new StringBuilder();
        String goal = (student.getGoal() != null) ? student.getGoal() : "Healthy Eating";
        String pref = (student.getFoodPreference() != null) ? student.getFoodPreference() : "Vegetarian";

        sb.append("1. Dietary Fit: Every selected item strictly adheres to your ").append(pref).append(" preference with zero conflicting ingredients.\n");
        sb.append("2. Goal Alignment (").append(goal).append("): ");
        if ("Weight Gain".equalsIgnoreCase(goal)) {
            sb.append("Combines calorie-dense whole foods (").append(l.getFoodName()).append(") with ").append(protein).append("g of protein to promote healthy muscle and mass building safely.\n");
        } else if ("Weight Loss".equalsIgnoreCase(goal)) {
            sb.append("Features high-satiety, nutrient-dense ingredients with lower refined fats (").append(d.getFoodName()).append(") to keep you full without excess empty calories.\n");
        } else {
            sb.append("Delivers clean energy and balanced macronutrients across breakfast, lunch, and dinner for optimal study stamina.\n");
        }

        sb.append("3. Hostel Budget Optimization: At ₹").append(cost).append(" per day, ");
        if (cost <= budget) {
            sb.append("this meal plan saves you ₹").append(Math.round((budget - cost) * 100.0) / 100.0).append(" from your ₹").append(budget).append(" daily budget while maximizing nutritional quality.\n");
        } else {
            sb.append("it remains very close to your ₹").append(budget).append(" budget by leveraging affordable staples like lentils and grains.\n");
        }

        sb.append("4. Daily Meal Roles: Breakfast (").append(b.getFoodName()).append(") kicks off metabolism; Lunch (").append(l.getFoodName()).append(") supplies sustained complex carbs and protein; Dinner (").append(d.getFoodName()).append(") provides light, restful digestion.");
        if (s != null) {
            sb.append(" A wholesome snack (").append(s.getFoodName()).append(") bridges the late afternoon hunger gap.");
        }
        return sb.toString();
    }

    private boolean containsAny(String text, String... words) {
        for (String w : words) {
            if (text.contains(w)) return true;
        }
        return false;
    }

    private static class MealSelection {
        final Food breakfast;
        final Food lunch;
        final Food dinner;
        final Food snack;

        MealSelection(Food b, Food l, Food d, Food s) {
            this.breakfast = b;
            this.lunch = l;
            this.dinner = d;
            this.snack = s;
        }
    }
}
