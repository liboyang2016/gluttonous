package com.gluttonous.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record FoodOptionGroupRequest(
        @NotNull(message = "菜品 ID 不能为空") Long foodId,
        @NotBlank(message = "规格组名称不能为空") String name,
        Boolean required,
        Integer minSelect,
        Integer maxSelect,
        Integer displayOrder,
        Boolean active,
        @Valid List<FoodOptionRequest> options
) {
}
