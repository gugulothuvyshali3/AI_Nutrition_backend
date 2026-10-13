package com.nutrismart.service;

import com.nutrismart.model.Student;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class NutritionCalculator {

    public double calculateBMI(Student student) {
        if (student == null || student.getHeight() == null || student.getWeight() == null
                || student.getHeight() <= 0 || student.getWeight() <= 0) {
            return 0.0;
        }

        double heightMeters = student.getHeight() / 100.0;
        return Math.round((student.getWeight() / (heightMeters * heightMeters)) * 10.0) / 10.0;
    }

    public String getBMICategory(double bmi) {
        if (bmi <= 0) return "Not calculated (enter height & weight)";
        if (bmi < 18.5) return "Underweight";
        if (bmi < 24.9) return "Normal weight";
        if (bmi < 29.9) return "Overweight";
        return "Obesity range";
    }

    public double calculateBMR(Student student) {
        if (student == null) return 1500.0;

        double weight = (student.getWeight() != null && student.getWeight() > 0) ? student.getWeight() : 60.0;
        double height = (student.getHeight() != null && student.getHeight() > 0) ? student.getHeight() : 165.0;
        int age = (student.getAge() != null && student.getAge() > 0) ? student.getAge() : 20;
        String gender = (student.getGender() != null) ? student.getGender().toLowerCase() : "male";

        // Mifflin-St Jeor Equation
        double base = (10.0 * weight) + (6.25 * height) - (5.0 * age);
        if ("female".equals(gender)) {
            return Math.max(1000.0, base - 161.0);
        } else {
            return Math.max(1200.0, base + 5.0);
        }
    }

    public double calculateCalories(Student student) {
        double bmr = calculateBMR(student);
        String activity = (student.getActivityLevel() != null) ? student.getActivityLevel().toLowerCase() : "moderate";

        double multiplier;
        switch (activity) {
            case "sedentary":
                multiplier = 1.2;
                break;
            case "light":
                multiplier = 1.375;
                break;
            case "high":
            case "very active":
                multiplier = 1.725;
                break;
            case "moderate":
            default:
                multiplier = 1.55;
                break;
        }

        double maintenance = bmr * multiplier;
        String goal = (student.getGoal() != null) ? student.getGoal().toLowerCase() : "healthy eating";

        if (goal.contains("weight gain")) {
            maintenance += 350.0;
        } else if (goal.contains("weight loss")) {
            maintenance = Math.max(1200.0, maintenance - 350.0);
        }

        return Math.round(maintenance);
    }

    public double calculateProtein(Student student) {
        double weight = (student.getWeight() != null && student.getWeight() > 0) ? student.getWeight() : 60.0;
        String goal = (student.getGoal() != null) ? student.getGoal().toLowerCase() : "healthy eating";

        double factor = 1.0;
        if (goal.contains("weight gain")) {
            factor = 1.6;
        } else if (goal.contains("weight loss")) {
            factor = 1.3;
        } else {
            factor = 1.1;
        }

        return Math.round(weight * factor);
    }

    public Map<String, Object> calculate(Student student) {
        Map<String, Object> result = new LinkedHashMap<>();
        double bmi = calculateBMI(student);
        result.put("bmi", bmi);
        result.put("bmiCategory", getBMICategory(bmi));
        result.put("bmr", Math.round(calculateBMR(student)));
        result.put("calories", calculateCalories(student));
        result.put("protein", calculateProtein(student));
        return result;
    }
}
