package com.gluttonous.dto;

import com.gluttonous.model.Food;

import java.math.BigDecimal;

public record FoodResponse(
        Long id,
        Long restaurantId,
        Long categoryId,
        String categoryName,
        String name,
        String description,
        String imageUrl,
        BigDecimal price,
        Boolean available,
        Integer quotaLimit,
        Integer orderedQuantity,
        Integer remainingQuota
) {
    public static FoodResponse from(Food food) {
        return new FoodResponse(
                food.getId(),
                food.getRestaurant().getId(),
                food.getCategory() == null ? null : food.getCategory().getId(),
                food.getCategory() == null ? null : food.getCategory().getName(),
                food.getName(),
                food.getDescription(),
                food.getImageUrl(),
                food.getPrice(),
                food.getAvailable(),
                null,
                null,
                null
        );
    }

    public static FoodResponse from(com.gluttonous.model.EventFood eventFood) {
        Food food = eventFood.getFood();
        Integer remaining = eventFood.getQuotaLimit() == null ? null : eventFood.getRemainingQuota();
        return new FoodResponse(
                food.getId(),
                food.getRestaurant().getId(),
                food.getCategory() == null ? null : food.getCategory().getId(),
                food.getCategory() == null ? null : food.getCategory().getName(),
                food.getName(),
                food.getDescription(),
                food.getImageUrl(),
                food.getPrice(),
                food.getAvailable(),
                eventFood.getQuotaLimit(),
                eventFood.getOrderedQuantity(),
                remaining
        );
    }
}
