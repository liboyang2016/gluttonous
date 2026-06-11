package com.gluttonous.dto;

import com.gluttonous.model.Event;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record EventResponse(
        Long id,
        String name,
        LocalDate eventDate,
        String description,
        String status,
        boolean reservable,
        List<EventPickupStopResponse> pickupStops,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static EventResponse from(Event event) {
        return from(event, List.of());
    }

    public static EventResponse from(Event event, List<EventPickupStopResponse> pickupStops) {
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getEventDate(),
                event.getDescription(),
                event.getStatus().name(),
                event.isReservable(),
                pickupStops,
                event.getCreatedAt(),
                event.getUpdatedAt()
        );
    }
}
