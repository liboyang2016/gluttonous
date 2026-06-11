package com.gluttonous.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EventFoodRequest(
        @NotNull(message = "菜品 ID 不能为空") Long foodId,
        @Min(value = 1, message = "菜品限额必须大于 0") Integer quotaLimit
) {
}
