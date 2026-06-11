package com.gluttonous.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record FoodCategoryRequest(
        @NotNull(message = "餐厅 ID 不能为空") Long restaurantId,
        @NotBlank(message = "分类名称不能为空") String name,
        Integer displayOrder,
        Boolean active
) {
}
