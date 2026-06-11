package com.gluttonous.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

public record EventPickupStopRequest(
        @NotNull(message = "第几站不能为空")
        @Min(value = 1, message = "第几站必须大于 0")
        Integer stopNumber,
        Long pickupAddressId,
        String pickupAddress,
        String pickupAddressDescription,
        @NotNull(message = "预估到达时间不能为空")
        LocalTime estimatedArrivalTime,
        @NotNull(message = "预计停留时间不能为空")
        @Min(value = 1, message = "预计停留时间必须大于 0")
        Integer estimatedStayMinutes
) {
}
