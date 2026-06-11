package com.gluttonous.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateEventFoodsRequest(
        @NotNull(message = "Event 菜品列表不能为空") List<@Valid EventFoodRequest> items
) {
}
