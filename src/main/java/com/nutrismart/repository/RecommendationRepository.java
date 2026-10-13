package com.nutrismart.repository;

import com.nutrismart.model.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {
    List<Recommendation> findByStudentIdOrderByIdDesc(Long studentId);
    List<Recommendation> findAllByOrderByIdDesc();
}
