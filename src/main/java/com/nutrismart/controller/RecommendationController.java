package com.nutrismart.controller;

import com.nutrismart.model.Recommendation;
import com.nutrismart.repository.RecommendationRepository;
import com.nutrismart.service.RecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(originPatterns = "*")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final RecommendationRepository recommendationRepository;

    public RecommendationController(RecommendationService recommendationService,
                                    RecommendationRepository recommendationRepository) {
        this.recommendationService = recommendationService;
        this.recommendationRepository = recommendationRepository;
    }

    @PostMapping("/{studentId}")
    public ResponseEntity<?> generateRecommendation(@PathVariable Long studentId) {
        try {
            Recommendation recommendation = recommendationService.generateRecommendation(studentId);
            return ResponseEntity.status(HttpStatus.CREATED).body(recommendation);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error generating recommendation: " + e.getMessage()));
        }
    }

    @GetMapping
    public List<Recommendation> getAllRecommendations() {
        return recommendationRepository.findAllByOrderByIdDesc();
    }

    @GetMapping("/student/{studentId}")
    public List<Recommendation> getRecommendationsByStudent(@PathVariable Long studentId) {
        return recommendationRepository.findByStudentIdOrderByIdDesc(studentId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recommendation> getRecommendationById(@PathVariable Long id) {
        return recommendationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecommendation(@PathVariable Long id) {
        if (!recommendationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        recommendationRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Recommendation deleted successfully"));
    }
}
