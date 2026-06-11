package com.gluttonous.repository;

import com.gluttonous.model.Food;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FoodRepository extends JpaRepository<Food, Long> {
    @EntityGraph(attributePaths = {"restaurant", "category"})
    List<Food> findByRestaurantId(Long restaurantId);

    @EntityGraph(attributePaths = {"restaurant", "category"})
    List<Food> findByRestaurantIdAndAvailableTrue(Long restaurantId);

    @Modifying
    @Query("delete from Food f where f.restaurant.id = :restaurantId")
    void deleteByRestaurantId(@Param("restaurantId") Long restaurantId);
}
