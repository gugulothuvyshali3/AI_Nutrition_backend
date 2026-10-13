package com.nutrismart.controller;

import com.nutrismart.model.NutritionReference;
import com.nutrismart.service.NutritionLookupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nutrition")
@CrossOrigin(originPatterns = "*")
public class NutritionController {

    private final NutritionLookupService nutritionLookupService;

    public NutritionController(NutritionLookupService nutritionLookupService) {
        this.nutritionLookupService = nutritionLookupService;
    }

    @GetMapping("/lookup")
    public ResponseEntity<Map<String, Object>> lookupNutrition(
            @RequestParam String query,
            @RequestParam(required = false, defaultValue = "100") Double quantity) {
        try {
            Map<String, Object> result = nutritionLookupService.lookupNutrition(query, quantity);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<NutritionReference>> searchReferences(
            @RequestParam(required = false) String query) {
        return ResponseEntity.ok(nutritionLookupService.searchReferences(query));
    }
}
