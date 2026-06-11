package com.gluttonous.dto;

import com.gluttonous.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(Long eventId, String eventName, List<Item> items, BigDecimal totalAmount) {
    public static CartResponse from(List<CartItem> cartItems) {
        List<Item> items = cartItems.stream().map(Item::from).toList();
        BigDecimal total = items.stream()
                .map(Item::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Long eventId = cartItems.isEmpty() || cartItems.get(0).getEvent() == null ? null : cartItems.get(0).getEvent().getId();
        String eventName = cartItems.isEmpty() || cartItems.get(0).getEvent() == null ? null : cartItems.get(0).getEvent().getName();
        return new CartResponse(eventId, eventName, items, total);
    }

    public record Item(Long foodId, Long restaurantId, String restaurantName, String name, BigDecimal price, int quantity, BigDecimal subtotal) {
        public static Item from(CartItem cartItem) {
            BigDecimal subtotal = cartItem.getFood().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            return new Item(
                    cartItem.getFood().getId(),
                    cartItem.getFood().getRestaurant().getId(),
                    cartItem.getFood().getRestaurant().getName(),
                    cartItem.getFood().getName(),
                    cartItem.getFood().getPrice(),
                    cartItem.getQuantity(),
                    subtotal
            );
        }
    }
}
