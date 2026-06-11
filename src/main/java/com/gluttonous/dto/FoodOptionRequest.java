package com.gluttonous.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record FoodOptionRequest(
        Long id,
        @NotBlank(message = "规格选项名称不能为空") String name,
        BigDecimal priceDelta,
        Integer displayOrder,
        Boolean active
) {
}
