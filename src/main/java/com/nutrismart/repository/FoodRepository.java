package com.nutrismart.repository;

import com.nutrismart.model.Food;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    List<Food> findByCategoryIgnoreCase(String category);

    List<Food> findByPriceLessThanEqual(Double maxPrice);

    List<Food> findByFoodNameContainingIgnoreCase(String name);

    @Query("SELECT f FROM Food f WHERE " +
           "(:query IS NULL OR :query = '' OR LOWER(f.foodName) LIKE LOWER(CONCAT('%', :query, '%'))) AND " +
           "(:category IS NULL OR :category = 'All' OR LOWER(f.category) = LOWER(:category)) AND " +
           "(:maxPrice IS NULL OR f.price <= :maxPrice) " +
           "ORDER BY f.price ASC")
    List<Food> filterFoods(@Param("query") String query,
                           @Param("category") String category,
                           @Param("maxPrice") Double maxPrice);
}
