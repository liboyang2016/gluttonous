package com.gluttonous.dto;

import com.gluttonous.model.PickupAddress;

public record PickupAddressResponse(Long id, String address, String description) {
    public static PickupAddressResponse from(PickupAddress address) {
        return new PickupAddressResponse(address.getId(), address.getAddress(), address.getDescription());
    }
}
