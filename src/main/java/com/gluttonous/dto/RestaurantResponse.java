package com.gluttonous.dto;

import com.gluttonous.model.Restaurant;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String logoUrl,
        String coverUrl,
        BigDecimal rating,
        Integer monthlySales,
        String announcement,
        String businessHours,
        String status,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String phone,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getLogoUrl(),
                restaurant.getCoverUrl(),
                restaurant.getRating(),
                restaurant.getMonthlySales(),
                restaurant.getAnnouncement(),
                restaurant.getBusinessHours(),
                restaurant.getEffectiveStatus().name(),
                restaurant.getAddress(),
                restaurant.getLatitude(),
                restaurant.getLongitude(),
                restaurant.getPhone(),
                restaurant.getCreatedAt(),
                restaurant.getUpdatedAt()
        );
    }
}
