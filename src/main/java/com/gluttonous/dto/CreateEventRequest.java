package com.gluttonous.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateEventRequest(
        @NotBlank(message = "Event 名称不能为空") String name,
        @NotNull(message = "Event 日期不能为空") LocalDate eventDate,
        String description,
        @Valid List<EventPickupStopRequest> pickupStops
) {
}
