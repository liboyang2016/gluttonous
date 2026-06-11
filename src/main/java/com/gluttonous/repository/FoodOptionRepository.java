package com.gluttonous.repository;

import com.gluttonous.model.FoodOption;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodOptionRepository extends JpaRepository<FoodOption, Long> {
}
