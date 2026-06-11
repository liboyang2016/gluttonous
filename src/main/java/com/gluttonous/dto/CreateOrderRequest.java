package com.gluttonous.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
        @NotNull(message = "Event ID 不能为空") Long eventId,
        Long restaurantId,
        @NotBlank(message = "收货人不能为空") String receiverName,
        @NotBlank(message = "联系电话不能为空") String receiverPhone,
        @NotBlank(message = "配送地址不能为空") String deliveryAddress,
        String remark
) {
}
