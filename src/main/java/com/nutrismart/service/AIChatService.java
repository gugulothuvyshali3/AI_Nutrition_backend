package com.nutrismart.service;

import com.nutrismart.model.Food;
import com.nutrismart.repository.FoodRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AIChatService {

    private final FoodRepository foodRepository;

    public AIChatService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public Map<String, Object> generateReply(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return Map.of(
                    "reply", "Hello! 👋 I'm your **NutriSmart AI Assistant**. How can I help you with your meal planning, hostel diet, or navigating this app today?",
                    "suggestions", getGeneralSuggestions()
            );
        }

        String query = userMessage.toLowerCase().trim();

        // 1. About the App / How it works
        if (matches(query, "how does this app work", "what is this app", "about app", "how to use", "features", "what can you do", "help me use")) {
            return Map.of(
                    "reply", "🥗 **Welcome to NutriSmart AI — Student Nutrition Advisor!**\n\n" +
                            "Here is how you can use this platform:\n\n" +
                            "1. **Student Details Profile (👩‍🎓)**: Enter your age, gender, height, weight, activity level, and daily budget (e.g. ₹100). The app automatically calculates your **BMI**, **BMR**, and **Daily Calorie Needs** using verified ICMR formulas.\n" +
                            "2. **Personalized Recommendations (✨)**: Generate AI-optimized daily meal plans (Breakfast, Lunch, Dinner, Snack) that strictly fit within your daily budget and nutrition targets.\n" +
                            "3. **Food Database (🥗)**: Browse and search 30+ verified hostel-friendly foods with exact market prices, calories, protein, carbs, and fats.\n" +
                            "4. **Interactive Dashboard (📊)**: Track your macro breakdown, budget utilization, and nutritional adequacy in real-time.\n" +
                            "5. **Account & Registration (🔐)**: Register or login to save your profile and meal history anytime!",
                    "suggestions", List.of("How to get recommendations?", "High protein under ₹100", "Best hostel breakfast")
            );
        }

        // 2. High Protein queries
        if (matches(query, "protein", "high protein", "build muscle", "muscle", "gym", "protein source")) {
            boolean isVeg = query.contains("veg") && !query.contains("non");
            String vegNote = isVeg ? " (Vegetarian)" : "";

            return Map.of(
                    "reply", "💪 **Top Affordable Protein Sources for Hostel Students" + vegNote + ":**\n\n" +
                            "• **Eggs** (~₹14 for 2 boiled eggs) → **12.6g Protein** (Highest biological value!)\n" +
                            "• **Sattu Drink / Roasted Chana** (~₹10 - ₹15) → **10g - 14g Protein** (Affordable, no cooking needed!)\n" +
                            "• **Moong Dal / Sprouts** (~₹15 bowl) → **9g - 12g Protein** (Rich in fiber & micronutrients)\n" +
                            "• **Paneer** (80g cube ~₹30) → **14g Protein** (Great for vegetarians)\n" +
                            "• **Curd / Dahi** (1 cup ~₹10) → **3.5g Protein** (Aids digestion and gut health)\n" +
                            "• **Peanut Butter / Roasted Peanuts** (30g ~₹10) → **7g Protein** (Healthy fats + energy)\n\n" +
                            "💡 *Pro-tip: Combining grains with lentils (like Khichdi or Dal + Rice) provides a complete amino acid profile!*",
                    "suggestions", List.of("Vegetarian plan under ₹80", "High protein under ₹100", "Late-night study snacks")
            );
        }

        // 3. Budget queries (e.g. under 50, under 100, cheap, affordable)
        if (matches(query, "50", "100", "budget", "cheap", "cost", "affordable", "money", "save money", "pocket money")) {
            return Map.of(
                    "reply", "💰 **Hostel Budget Meal Blueprint under ₹100/day:**\n\n" +
                            "• 🌅 **Breakfast (₹20)**: Poha with Peanuts & Veggies OR 2 Boiled Eggs with Banana (~250 kcal, 8g protein)\n" +
                            "• 🍛 **Lunch (₹35)**: Dal Tadka with 2 Chapatis + Onion/Cucumber Salad (~420 kcal, 14g protein)\n" +
                            "• ☕ **Evening Snack (₹10)**: Roasted Chana / Makhana with Masala Chai (~120 kcal, 5g protein)\n" +
                            "• 🍲 **Dinner (₹35)**: Rajma or Chole with Steamed Rice (~450 kcal, 15g protein)\n\n" +
                            "📊 **Total Summary**: ~₹100 spent | ~1,240 kcal | ~42g Protein! Check the **Recommendations** page to generate a customized plan matching your exact target!",
                    "suggestions", List.of("What can I eat for ₹50?", "How to get recommendations?", "Foods in database")
            );
        }

        // 4. Vegetarian / Vegan specific queries
        if (matches(query, "vegetarian", "veg", "vegan", "plant based")) {
            return Map.of(
                    "reply", "🌱 **Vegetarian & Vegan Nutrition Hacks for Students:**\n\n" +
                            "1. **Combine Pulses & Cereals**: Dal + Rice or Roti + Chana completes essential amino acids that plant proteins lack individually.\n" +
                            "2. **The Power of Sattu & Sprouts**: Keep roasted chana powder (Sattu) in your hostel room. Mix 2 spoons with water, lemon, and salt for an instant ₹12 protein shake!\n" +
                            "3. **Dairy Boost**: A glass of milk (₹12) + 1 cup curd (₹10) adds 10g high-quality protein and keeps your gut healthy.\n" +
                            "4. **Iron & Vitamin C pairing**: Squeeze fresh lemon over your dal/chana to increase plant-iron absorption by up to 300%!",
                    "suggestions", List.of("High protein vegetarian under ₹100", "Snacks for late night", "How to calculate BMI")
            );
        }

        // 5. Late-night study snacks / Exams
        if (matches(query, "late night", "study", "exam", "night", "snack", "hungry at night", "tired", "sleep")) {
            return Map.of(
                    "reply", "🌙 **Smart Late-Night Study Snacks (No Cooking Required!):**\n\n" +
                            "• **Roasted Chana & Peanuts**: Sustained energy with zero sugar crashes (~₹10).\n" +
                            "• **Banana with Peanut Butter**: Rich in magnesium and potassium, calms nerves while providing slow-burning carbs.\n" +
                            "• **Warm Milk with Turmeric**: Promotes restful sleep after study sessions and aids recovery.\n" +
                            "• **Makhana (Fox Nuts)**: Low calorie, crunchy, and packed with antioxidants.\n\n" +
                            "🚫 *Avoid: Maggi or high-sodium chips late at night, as they cause sodium-induced dehydration and morning fatigue!*",
                    "suggestions", List.of("Hostel breakfast ideas", "Budget meal under ₹100", "How does this app work")
            );
        }

        // 6. BMI, BMR, Calorie calculation
        if (matches(query, "bmi", "bmr", "calorie", "calculate", "formula", "weight loss", "weight gain")) {
            return Map.of(
                    "reply", "⚖️ **How NutriSmart AI Calculates Your Nutritional Needs:**\n\n" +
                            "1. **BMI (Body Mass Index)**: \\(\\text{Weight (kg)} / [\\text{Height (m)}]^2\\)\n" +
                            "   • Under 18.5: Underweight\n" +
                            "   • 18.5 – 24.9: Healthy Normal\n" +
                            "   • 25.0+: Overweight\n" +
                            "2. **BMR (Basal Metabolic Rate)**: Uses the **Harris-Benedict Equation** adjusted for gender, age, height, and weight to determine the calories your body burns at rest.\n" +
                            "3. **TDEE (Daily Calories)**: Multiplies BMR by your activity level factor (Sedentary, Light, Moderate, Very Active).\n\n" +
                            "👉 Head over to the **Student Details** tab to see your personalized numbers calculated automatically!",
                    "suggestions", List.of("Go to Student Details", "How does this app work", "What foods are available")
            );
        }

        // 7. Foods available / Database query
        if (matches(query, "food", "database", "menu", "list", "dishes", "item", "available")) {
            List<Food> foods = foodRepository.findAll();
            String sampleList = foods.stream()
                    .limit(6)
                    .map(f -> "• " + f.getFoodName() + " (₹" + f.getPrice().intValue() + ", " + f.getCalories().intValue() + " kcal, " + f.getProtein() + "g protein)")
                    .collect(Collectors.joining("\n"));

            return Map.of(
                    "reply", "🥗 **NutriSmart AI Food Database:**\n\n" +
                            "We have 30+ verified dishes with Indian market pricing and nutrient breakdowns. Here is a quick preview:\n\n" +
                            sampleList + "\n\n" +
                            "👉 Browse all items with filters on the **Foods (🥗)** page!",
                    "suggestions", List.of("High protein under ₹100", "Vegetarian plan under ₹80", "How to get recommendations")
            );
        }

        // Default friendly helpful response
        return Map.of(
                "reply", "🤖 **NutriSmart AI Assistant:**\n\n" +
                        "I'm here to help you get the best nutrition on a student budget!\n\n" +
                        "You can ask me anything about:\n" +
                        "• **Navigating the App**: How to register, calculate BMI, and get daily meal plans.\n" +
                        "• **Budget Diet Hacks**: Eating high-protein on ₹50, ₹100, or ₹150 a day.\n" +
                        "• **Hostel Living**: Healthy snacks for late-night study, mess food survival tips.\n" +
                        "• **Dietary Goals**: Vegetarian/Vegan meal options, muscle gain, or fat loss.",
                "suggestions", getGeneralSuggestions()
        );
    }

    private boolean matches(String query, String... keywords) {
        for (String kw : keywords) {
            if (query.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private List<String> getGeneralSuggestions() {
        return List.of(
                "How does this app work?",
                "High protein under ₹100",
                "Best vegetarian hostel meals",
                "Late-night study snacks",
                "How are calories & BMI calculated?"
        );
    }
}
