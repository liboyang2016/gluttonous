package com.gluttonous.dto;

import com.gluttonous.model.FoodOptionGroup;

import java.util.List;

public record FoodOptionGroupResponse(
        Long id,
        Long foodId,
        String name,
        Boolean required,
        Integer minSelect,
        Integer maxSelect,
        Integer displayOrder,
        Boolean active,
        List<FoodOptionResponse> options
) {
    public static FoodOptionGroupResponse from(FoodOptionGroup group) {
        return new FoodOptionGroupResponse(
                group.getId(),
                group.getFood().getId(),
                group.getName(),
                group.getRequired(),
                group.getMinSelect(),
                group.getMaxSelect(),
                group.getDisplayOrder(),
                group.getActive(),
                group.getOptions().stream().map(FoodOptionResponse::from).toList()
        );
    }
}
