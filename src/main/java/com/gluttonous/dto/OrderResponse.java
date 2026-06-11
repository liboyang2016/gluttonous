package com.gluttonous.dto;

import com.gluttonous.model.Order;
import com.gluttonous.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long eventId,
        String eventName,
        Long restaurantId,
        String restaurantName,
        List<Item> items,
        BigDecimal totalAmount,
        String status,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String remark,
        LocalDateTime createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getEvent() == null ? null : order.getEvent().getId(),
                order.getEventName(),
                order.getRestaurantId(),
                order.getRestaurantName(),
                order.getItems().stream().map(Item::from).toList(),
                order.getTotalAmount(),
                order.getStatus().name(),
                order.getReceiverName(),
                order.getReceiverPhone(),
                order.getDeliveryAddress(),
                order.getRemark(),
                order.getCreatedAt()
        );
    }

    public record Item(Long foodId, String name, BigDecimal price, int quantity, BigDecimal subtotal) {
        public static Item from(OrderItem item) {
            return new Item(item.getFoodId(), item.getFoodName(), item.getPrice(), item.getQuantity(), item.getSubtotal());
        }
    }
}
