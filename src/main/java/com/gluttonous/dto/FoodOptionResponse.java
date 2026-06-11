package com.gluttonous.dto;

import com.gluttonous.model.FoodOption;

import java.math.BigDecimal;

public record FoodOptionResponse(
        Long id,
        String name,
        BigDecimal priceDelta,
        Integer displayOrder,
        Boolean active
) {
    public static FoodOptionResponse from(FoodOption option) {
        return new FoodOptionResponse(
                option.getId(),
                option.getName(),
                option.getPriceDelta(),
                option.getDisplayOrder(),
                option.getActive()
        );
    }
}
