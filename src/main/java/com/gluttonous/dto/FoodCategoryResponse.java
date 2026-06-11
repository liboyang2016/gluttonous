package com.gluttonous.dto;

import com.gluttonous.model.FoodCategory;

public record FoodCategoryResponse(
        Long id,
        Long restaurantId,
        String name,
        Integer displayOrder,
        Boolean active
) {
    public static FoodCategoryResponse from(FoodCategory category) {
        return new FoodCategoryResponse(
                category.getId(),
                category.getRestaurant().getId(),
                category.getName(),
                category.getDisplayOrder(),
                category.getActive()
        );
    }
}
