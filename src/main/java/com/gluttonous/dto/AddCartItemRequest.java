package com.gluttonous.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddCartItemRequest(
        @NotNull(message = "Event ID 不能为空") Long eventId,
        @NotNull(message = "菜品 ID 不能为空") Long foodId,
        @Min(value = 1, message = "数量必须大于 0") int quantity
) {
}
