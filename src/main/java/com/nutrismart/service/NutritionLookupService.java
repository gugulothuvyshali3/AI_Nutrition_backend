package com.nutrismart.service;

import com.nutrismart.model.NutritionReference;
import com.nutrismart.repository.NutritionReferenceRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class NutritionLookupService {

    private final NutritionReferenceRepository referenceRepository;

    public NutritionLookupService(NutritionReferenceRepository referenceRepository) {
        this.referenceRepository = referenceRepository;
    }

    public Map<String, Object> lookupNutrition(String query, Double quantityGrams) {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Food query cannot be empty");
        }

        double grams = (quantityGrams != null && quantityGrams > 0) ? quantityGrams : 100.0;
        String cleanQuery = query.trim().toLowerCase();

        // 1. Try exact or alias match
        List<NutritionReference> matches = referenceRepository.findExactOrAliasMatch(cleanQuery);
        NutritionReference ref = null;

        if (!matches.isEmpty()) {
            ref = matches.get(0);
        } else {
            // 2. Try partial search
            List<NutritionReference> searchResults = referenceRepository.searchByQuery(cleanQuery);
            if (!searchResults.isEmpty()) {
                ref = searchResults.get(0);
            }
        }

        Map<String, Object> response = new LinkedHashMap<>();

        if (ref != null) {
            // Apply formula: Nutrition for selected quantity = Nutrition per 100 g × Selected quantity in grams / 100
            double factor = grams / 100.0;
            double calories = Math.round(ref.getCaloriesPer100g() * factor * 10.0) / 10.0;
            double protein = Math.round(ref.getProteinPer100g() * factor * 10.0) / 10.0;
            double carbs = Math.round(ref.getCarbohydratesPer100g() * factor * 10.0) / 10.0;
            double fat = Math.round(ref.getFatPer100g() * factor * 10.0) / 10.0;
            double estimatedPrice = Math.round((ref.getDefaultPrice() != null ? ref.getDefaultPrice() * factor : 10.0 * factor) * 100.0) / 100.0;

            response.put("found", true);
            response.put("foodName", ref.getFoodName());
            response.put("matchedQuery", query);
            response.put("quantityGrams", grams);
            response.put("servingUnit", ref.getStandardUnit() != null ? ref.getStandardUnit() : "g");
            response.put("calories", calories);
            response.put("protein", protein);
            response.put("carbohydrates", carbs);
            response.put("fat", fat);
            response.put("estimatedPrice", Math.max(1.0, estimatedPrice));
            response.put("category", ref.getCategory());
            response.put("source", ref.getSource());
            response.put("formula", "Nutrition = (Per 100g × " + grams + "g) / 100");
            response.put("per100g", Map.of(
                    "calories", ref.getCaloriesPer100g(),
                    "protein", ref.getProteinPer100g(),
                    "carbohydrates", ref.getCarbohydratesPer100g(),
                    "fat", ref.getFatPer100g()
            ));
        } else {
            // Not found in local verified reference database
            List<NutritionReference> suggestions = referenceRepository.findAll().stream()
                    .filter(item -> item.getFoodName().toLowerCase().contains(cleanQuery) ||
                                    cleanQuery.contains(item.getFoodName().toLowerCase()))
                    .limit(5)
                    .toList();

            response.put("found", false);
            response.put("foodName", query);
            response.put("quantityGrams", grams);
            response.put("message", "No verified nutrition data found for '" + query + "'. You can select a suggestion or enter values manually.");
            response.put("suggestions", suggestions);
        }

        return response;
    }

    public List<NutritionReference> searchReferences(String query) {
        if (query == null || query.isBlank()) {
            return referenceRepository.findAll();
        }
        return referenceRepository.searchByQuery(query.trim().toLowerCase());
    }
}
