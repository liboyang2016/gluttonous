package com.gluttonous.repository;

import com.gluttonous.model.FoodCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodCategoryRepository extends JpaRepository<FoodCategory, Long> {
    List<FoodCategory> findByRestaurantIdOrderByDisplayOrderAscIdAsc(Long restaurantId);
}
