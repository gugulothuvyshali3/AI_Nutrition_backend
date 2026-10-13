package com.nutrismart.service;

import com.nutrismart.model.Food;
import com.nutrismart.model.NutritionReference;
import com.nutrismart.repository.FoodRepository;
import com.nutrismart.repository.NutritionReferenceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class FoodDataSeeder {

    @Bean
    CommandLineRunner seedInitialFoods(FoodRepository foodRepository,
                                       NutritionReferenceRepository nutritionReferenceRepository) {
        return args -> {
            // 1. Seed Verified Reference Nutrition Database (per 100g)
            if (nutritionReferenceRepository.count() == 0) {
                List<NutritionReference> references = List.of(
                        new NutritionReference("Rice", "cooked rice, steamed rice, white rice, chawal", 130.0, 2.7, 28.0, 0.3, 10.0, 150.0, "Vegan", "bowl", "ICMR-NIN & USDA FoodData"),
                        new NutritionReference("Brown Rice", "brown cooked rice", 123.0, 2.7, 25.6, 1.0, 15.0, 150.0, "Vegan", "bowl", "ICMR-NIN & USDA FoodData"),
                        new NutritionReference("Chapati", "roti, fulka, wheat roti, whole wheat chapati", 297.0, 9.0, 55.0, 7.5, 5.0, 35.0, "Vegan", "piece", "ICMR-NIN Verified"),
                        new NutritionReference("Dal", "toor dal, yellow dal, cooked dal, dal tadka, lentils", 116.0, 9.0, 20.1, 0.4, 15.0, 150.0, "Vegan", "bowl", "ICMR-NIN Verified"),
                        new NutritionReference("Moong Dal", "green gram, moong dal tadka, split moong", 105.0, 7.0, 19.0, 0.4, 14.0, 150.0, "Vegan", "bowl", "ICMR-NIN Verified"),
                        new NutritionReference("Chole", "chickpeas, kabuli chana, chana masala", 164.0, 8.9, 27.4, 2.6, 20.0, 150.0, "Vegan", "bowl", "ICMR-NIN Verified"),
                        new NutritionReference("Rajma", "kidney beans, rajma curry", 127.0, 8.7, 22.8, 0.5, 20.0, 150.0, "Vegan", "bowl", "ICMR-NIN Verified"),
                        new NutritionReference("Egg", "boiled egg, egg, chicken egg, eggs", 143.0, 12.6, 0.7, 9.5, 7.0, 50.0, "Non-Vegetarian", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Banana", "yellow banana, kela, fresh banana", 89.0, 1.1, 22.8, 0.3, 5.0, 100.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Apple", "fresh apple, seb, red apple", 52.0, 0.3, 13.8, 0.2, 15.0, 120.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Milk", "toned milk, cow milk, dairy milk, doodh", 60.0, 3.2, 4.8, 3.2, 12.0, 200.0, "Vegetarian", "glass", "ICMR-NIN Verified"),
                        new NutritionReference("Curd", "dahi, yogurt, plain curd", 61.0, 3.5, 4.7, 3.3, 10.0, 100.0, "Vegetarian", "cup", "ICMR-NIN Verified"),
                        new NutritionReference("Oats", "rolled oats, oatmeal, quick oats", 389.0, 16.9, 66.3, 6.9, 12.0, 40.0, "Vegetarian", "bowl", "USDA FoodData Verified"),
                        new NutritionReference("Paneer", "cottage cheese, fresh paneer", 265.0, 18.3, 1.2, 20.8, 30.0, 80.0, "Vegetarian", "g", "ICMR-NIN Verified"),
                        new NutritionReference("Chicken", "chicken breast, cooked chicken, murgh", 165.0, 31.0, 0.0, 3.6, 35.0, 120.0, "Non-Vegetarian", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Fish", "rohu, catla, fish curry, cooked fish", 128.0, 26.0, 0.0, 2.7, 35.0, 100.0, "Non-Vegetarian", "piece", "ICMR-NIN Verified"),
                        new NutritionReference("Potato", "boiled potato, aloo, potato curry", 87.0, 1.9, 20.1, 0.1, 5.0, 100.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Sweet Potato", "shakarkandi, baked sweet potato", 86.0, 1.6, 20.1, 0.1, 8.0, 100.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Tomato", "fresh tomato, tamatar", 18.0, 0.9, 3.9, 0.2, 4.0, 80.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Spinach", "palak, green spinach, palak saag", 23.0, 2.9, 3.6, 0.4, 8.0, 100.0, "Vegan", "cup", "ICMR-NIN Verified"),
                        new NutritionReference("Peanuts", "roasted peanuts, groundnuts, moongfali", 567.0, 25.8, 16.1, 49.2, 10.0, 30.0, "Vegan", "g", "ICMR-NIN Verified"),
                        new NutritionReference("Almonds", "badam, raw almonds", 579.0, 21.2, 21.6, 49.9, 25.0, 20.0, "Vegan", "g", "USDA FoodData Verified"),
                        new NutritionReference("Poha", "flattened rice, aval, beaten rice", 130.0, 2.5, 28.0, 0.5, 12.0, 100.0, "Vegan", "plate", "ICMR-NIN Verified"),
                        new NutritionReference("Upma", "suji upma, rava upma", 155.0, 3.5, 25.0, 4.5, 15.0, 120.0, "Vegan", "plate", "ICMR-NIN Verified"),
                        new NutritionReference("Idli", "steamed idli, rice idli", 132.0, 4.2, 27.0, 0.4, 10.0, 100.0, "Vegan", "piece", "ICMR-NIN Verified"),
                        new NutritionReference("Soya Chunks", "mealmaker, soy chunks, soya nugget", 345.0, 52.0, 33.0, 0.5, 15.0, 40.0, "Vegan", "g", "ICMR-NIN Verified"),
                        new NutritionReference("Bread", "whole wheat bread, brown bread, white bread", 265.0, 9.0, 49.0, 3.2, 5.0, 60.0, "Vegan", "slice", "USDA FoodData Verified"),
                        new NutritionReference("Cucumber", "kheera, salad cucumber", 15.0, 0.7, 3.6, 0.1, 5.0, 100.0, "Vegan", "piece", "USDA FoodData Verified"),
                        new NutritionReference("Sprouts", "moong sprouts, sprouted green gram", 105.0, 7.0, 19.0, 0.4, 12.0, 80.0, "Vegan", "cup", "ICMR-NIN Verified"),
                        new NutritionReference("Buttermilk", "chaas, mattha, spiced buttermilk", 40.0, 2.0, 3.0, 1.5, 8.0, 200.0, "Vegetarian", "glass", "ICMR-NIN Verified")
                );
                nutritionReferenceRepository.saveAll(references);
                System.out.println("Seeded " + references.size() + " verified nutrition references.");
            }

            // 2. Seed Foods if empty
            if (foodRepository.count() == 0) {
                List<Food> sampleFoods = List.of(
                        new Food("Oats with Milk & Honey", 18.0, 220.0, 8.5, 38.0, 4.2, 150.0, "g", "Verified Nutrition Database", "Vegetarian", "Breakfast",
                                "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?auto=format&fit=crop&w=600&q=80"),
                        new Food("Poha with Peanuts & Veggies", 15.0, 210.0, 5.0, 35.0, 5.5, 150.0, "g", "Verified Nutrition Database", "Vegan", "Breakfast",
                                "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?auto=format&fit=crop&w=600&q=80"),
                        new Food("Idli & Sambar (2 pcs)", 20.0, 180.0, 6.0, 34.0, 2.0, 180.0, "g", "Verified Nutrition Database", "Vegan", "Breakfast",
                                "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=600&q=80"),
                        new Food("Boiled Eggs (2 pcs)", 14.0, 144.0, 12.6, 0.8, 9.6, 100.0, "g", "Verified Nutrition Database", "Non-Vegetarian", "Breakfast",
                                "https://images.unsplash.com/photo-1525351484163-7529414344d8?auto=format&fit=crop&w=600&q=80"),
                        new Food("Whole Wheat Chapati (2 pcs)", 10.0, 200.0, 6.2, 38.0, 1.8, 70.0, "g", "Verified Nutrition Database", "Vegan", "Breakfast",
                                "https://images.unsplash.com/photo-1626074353765-517a681e40be?auto=format&fit=crop&w=600&q=80"),
                        new Food("Vegetable Upma", 15.0, 190.0, 4.8, 32.0, 4.0, 150.0, "g", "Verified Nutrition Database", "Vegan", "Breakfast",
                                "https://images.unsplash.com/photo-1601050690597-df0568f70950?auto=format&fit=crop&w=600&q=80"),
                        new Food("Masala Omelette with Onion", 20.0, 160.0, 11.5, 2.5, 11.0, 110.0, "g", "Verified Nutrition Database", "Non-Vegetarian", "Breakfast",
                                "https://images.unsplash.com/photo-1510693206972-df098062cb71?auto=format&fit=crop&w=600&q=80"),
                        new Food("Paneer Bhurji with 1 Roti", 35.0, 280.0, 14.0, 22.0, 14.0, 160.0, "g", "Verified Nutrition Database", "Vegetarian", "Breakfast",
                                "https://images.unsplash.com/photo-1567337710282-00832b415979?auto=format&fit=crop&w=600&q=80"),

                        new Food("Steamed White Rice (1 bowl)", 10.0, 180.0, 3.5, 39.0, 0.4, 150.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1516684732162-798a0062be99?auto=format&fit=crop&w=600&q=80"),
                        new Food("Brown Rice (1 bowl)", 16.0, 170.0, 4.0, 36.0, 1.2, 150.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1586201375761-83865001e31c?auto=format&fit=crop&w=600&q=80"),
                        new Food("Toor Dal Tadka (1 bowl)", 15.0, 140.0, 8.5, 21.0, 2.5, 150.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1546833999-b9f581a1996d?auto=format&fit=crop&w=600&q=80"),
                        new Food("Moong Dal with Jeera (1 bowl)", 14.0, 125.0, 9.0, 18.0, 1.8, 150.0, "g", "Verified Nutrition Database", "Vegan", "Dinner",
                                "https://images.unsplash.com/photo-1585937421612-70a008356fbe?auto=format&fit=crop&w=600&q=80"),
                        new Food("Chole / Chickpeas Masala", 22.0, 210.0, 10.5, 32.0, 4.0, 160.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=600&q=80"),
                        new Food("Rajma / Kidney Bean Curry", 22.0, 200.0, 11.0, 30.0, 3.5, 160.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1546833999-b9f581a1996d?auto=format&fit=crop&w=600&q=80"),
                        new Food("Mixed Seasonal Vegetables / Sabzi", 16.0, 110.0, 3.2, 16.0, 3.8, 120.0, "g", "Verified Nutrition Database", "Vegan", "Dinner",
                                "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80"),
                        new Food("Palak / Spinach Sabzi", 15.0, 85.0, 4.0, 10.0, 2.5, 120.0, "g", "Verified Nutrition Database", "Vegan", "Dinner",
                                "https://images.unsplash.com/photo-1576045057995-568f588f82fb?auto=format&fit=crop&w=600&q=80"),
                        new Food("Chicken Curry with Gravy", 45.0, 260.0, 24.0, 6.0, 14.0, 180.0, "g", "Verified Nutrition Database", "Non-Vegetarian", "Lunch",
                                "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?auto=format&fit=crop&w=600&q=80"),
                        new Food("Egg Curry (2 eggs in mild gravy)", 28.0, 195.0, 14.0, 7.0, 12.0, 160.0, "g", "Verified Nutrition Database", "Non-Vegetarian", "Dinner",
                                "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?auto=format&fit=crop&w=600&q=80"),
                        new Food("Fish Curry (Home Style)", 48.0, 220.0, 22.0, 4.0, 10.0, 180.0, "g", "Verified Nutrition Database", "Non-Vegetarian", "Lunch",
                                "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?auto=format&fit=crop&w=600&q=80"),
                        new Food("Paneer Butter Masala / Curry", 40.0, 290.0, 15.0, 11.0, 20.0, 160.0, "g", "Verified Nutrition Database", "Vegetarian", "Dinner",
                                "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?auto=format&fit=crop&w=600&q=80"),
                        new Food("Soya Chunks Masala", 18.0, 185.0, 18.0, 14.0, 2.5, 140.0, "g", "Verified Nutrition Database", "Vegan", "Lunch",
                                "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=600&q=80"),
                        new Food("Khichdi with Moong Dal & Ghee", 22.0, 230.0, 8.5, 38.0, 5.0, 180.0, "g", "Verified Nutrition Database", "Vegetarian", "Dinner",
                                "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=600&q=80"),

                        new Food("Fresh Yellow Banana (2 pcs)", 10.0, 180.0, 2.2, 45.0, 0.6, 200.0, "g", "Verified Nutrition Database", "Vegan", "Snack",
                                "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?auto=format&fit=crop&w=600&q=80"),
                        new Food("Fresh Red Apple", 18.0, 80.0, 0.5, 20.0, 0.3, 150.0, "g", "Verified Nutrition Database", "Vegan", "Snack",
                                "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?auto=format&fit=crop&w=600&q=80"),
                        new Food("Roasted Peanuts (Handful)", 10.0, 170.0, 7.5, 5.0, 14.0, 30.0, "g", "Verified Nutrition Database", "Vegan", "Snack",
                                "https://images.unsplash.com/photo-1567894340315-735d7c361db0?auto=format&fit=crop&w=600&q=80"),
                        new Food("Boiled Moong Sprouts Salad", 12.0, 120.0, 8.0, 19.0, 0.8, 100.0, "g", "Verified Nutrition Database", "Vegan", "Snack",
                                "https://images.unsplash.com/photo-1540420773420-3366772f4999?auto=format&fit=crop&w=600&q=80"),
                        new Food("Fresh Curd / Dahi (1 cup)", 12.0, 95.0, 5.5, 7.0, 4.5, 150.0, "g", "Verified Nutrition Database", "Vegetarian", "Snack",
                                "https://images.unsplash.com/photo-1488477181946-6428a0291777?auto=format&fit=crop&w=600&q=80"),
                        new Food("Toned Milk (1 glass / 200ml)", 14.0, 120.0, 6.4, 9.6, 6.0, 200.0, "ml", "Verified Nutrition Database", "Vegetarian", "Snack",
                                "https://images.unsplash.com/photo-1550583724-b2692b85b150?auto=format&fit=crop&w=600&q=80"),
                        new Food("Buttermilk / Chaas (1 glass)", 8.0, 45.0, 2.5, 3.5, 1.2, 200.0, "ml", "Verified Nutrition Database", "Vegetarian", "Snack",
                                "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?auto=format&fit=crop&w=600&q=80"),
                        new Food("Cucumber & Tomato Salad", 10.0, 40.0, 1.5, 8.0, 0.3, 120.0, "g", "Verified Nutrition Database", "Vegan", "Snack",
                                "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=600&q=80")
                );

                foodRepository.saveAll(sampleFoods);
                System.out.println("NutriSmartAI Food database seeded with " + sampleFoods.size() + " nutritious hostel foods.");
            }
        };
    }
}
