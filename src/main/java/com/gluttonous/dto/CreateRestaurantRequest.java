package com.gluttonous.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateRestaurantRequest(
        @NotBlank(message = "餐厅名称不能为空") String name,
        @NotBlank(message = "餐厅描述不能为空") String description,
        String logoUrl,
        String coverUrl,
        @NotNull(message = "评分不能为空")
        @DecimalMin(value = "0.0", message = "评分不能小于 0")
        @DecimalMax(value = "5.0", message = "评分不能大于 5")
        BigDecimal rating,
        @Min(value = 0, message = "月销量不能小于 0") Integer monthlySales,
        String announcement,
        String businessHours,
        String status,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String phone
) {
}
