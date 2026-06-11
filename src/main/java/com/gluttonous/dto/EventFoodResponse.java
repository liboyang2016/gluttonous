package com.gluttonous.dto;

import com.gluttonous.model.EventFood;

import java.math.BigDecimal;

public record EventFoodResponse(
        Long id,
        Long eventId,
        Long restaurantId,
        String restaurantName,
        Long foodId,
        String foodName,
        String description,
        BigDecimal price,
        Integer quotaLimit,
        int orderedQuantity,
        Integer remainingQuota
) {
    public static EventFoodResponse from(EventFood eventFood) {
        Integer remaining = eventFood.getQuotaLimit() == null ? null : eventFood.getRemainingQuota();
        return new EventFoodResponse(
                eventFood.getId(),
                eventFood.getEvent().getId(),
                eventFood.getFood().getRestaurant().getId(),
                eventFood.getFood().getRestaurant().getName(),
                eventFood.getFood().getId(),
                eventFood.getFood().getName(),
                eventFood.getFood().getDescription(),
                eventFood.getFood().getPrice(),
                eventFood.getQuotaLimit(),
                eventFood.getOrderedQuantity(),
                remaining
        );
    }
}
