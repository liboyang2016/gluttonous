package com.gluttonous.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateFoodRequest(
        @NotNull(message = "餐厅 ID 不能为空") Long restaurantId,
        Long categoryId,
        @NotBlank(message = "菜品名称不能为空") String name,
        String description,
        @NotBlank(message = "菜品图片 URL 不能为空") String imageUrl,
        @NotNull(message = "菜品价格不能为空")
        @DecimalMin(value = "0.01", message = "菜品价格必须大于 0")
        BigDecimal price,
        Boolean available
) {
}
