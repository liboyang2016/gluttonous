package com.gluttonous.repository;

import com.gluttonous.model.FoodOptionGroup;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodOptionGroupRepository extends JpaRepository<FoodOptionGroup, Long> {
    @EntityGraph(attributePaths = "options")
    List<FoodOptionGroup> findByFoodIdOrderByDisplayOrderAscIdAsc(Long foodId);
}
