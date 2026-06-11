package com.gluttonous.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateEventPickupStopsRequest(
        @NotNull(message = "取餐站点不能为空")
        @Valid List<EventPickupStopRequest> stops
) {
}
