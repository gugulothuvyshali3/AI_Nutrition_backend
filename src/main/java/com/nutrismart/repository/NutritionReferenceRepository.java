package com.nutrismart.repository;

import com.nutrismart.model.NutritionReference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NutritionReferenceRepository extends JpaRepository<NutritionReference, Long> {

    Optional<NutritionReference> findByFoodNameIgnoreCase(String foodName);

    @Query("SELECT n FROM NutritionReference n WHERE " +
           "LOWER(n.foodName) = LOWER(:name) OR " +
           "LOWER(n.aliases) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<NutritionReference> findExactOrAliasMatch(@Param("name") String name);

    @Query("SELECT n FROM NutritionReference n WHERE " +
           "LOWER(n.foodName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(n.aliases) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "ORDER BY LENGTH(n.foodName) ASC")
    List<NutritionReference> searchByQuery(@Param("query") String query);
}
