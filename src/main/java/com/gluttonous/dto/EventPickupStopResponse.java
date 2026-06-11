package com.gluttonous.dto;

import com.gluttonous.model.EventPickupStop;

import java.time.LocalTime;

public record EventPickupStopResponse(
        Long id,
        Integer stopNumber,
        Long pickupAddressId,
        String pickupAddress,
        String pickupAddressDescription,
        LocalTime estimatedArrivalTime,
        Integer estimatedStayMinutes
) {
    public static EventPickupStopResponse from(EventPickupStop stop) {
        return new EventPickupStopResponse(
                stop.getId(),
                stop.getStopNumber(),
                stop.getPickupAddress().getId(),
                stop.getPickupAddress().getAddress(),
                stop.getPickupAddress().getDescription(),
                stop.getEstimatedArrivalTime(),
                stop.getEstimatedStayMinutes()
        );
    }
}
