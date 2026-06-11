package com.gluttonous.service;

import com.gluttonous.dto.CreateOrderRequest;
import com.gluttonous.dto.OrderResponse;
import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.CartItem;
import com.gluttonous.model.Event;
import com.gluttonous.model.EventFood;
import com.gluttonous.model.Food;
import com.gluttonous.model.Order;
import com.gluttonous.model.OrderItem;
import com.gluttonous.model.Restaurant;
import com.gluttonous.model.User;
import com.gluttonous.repository.CartItemRepository;
import com.gluttonous.repository.EventFoodRepository;
import com.gluttonous.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final EventFoodRepository eventFoodRepository;
    private final EventService eventService;

    public OrderService(
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            EventFoodRepository eventFoodRepository,
            EventService eventService
    ) {
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.eventFoodRepository = eventFoodRepository;
        this.eventService = eventService;
    }

    @Transactional
    public OrderResponse createOrder(User user, CreateOrderRequest request) {
        Event event = eventService.resolveUserVisibleEvent(request.eventId());
        if (!event.isReservable()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "当前 Event 暂不可预订");
        }
        List<CartItem> allCartItems = cartItemRepository.findByUserAndEvent(user, event);
        if (allCartItems.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "购物车为空，无法下单");
        }

        List<CartItem> cartItems = filterCartItemsForOrder(allCartItems, request.restaurantId());
        if (cartItems.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "该商铺购物车为空，无法下单");
        }

        Restaurant restaurant = resolveSingleRestaurant(cartItems);
        if (!restaurant.isAvailableForOrder()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "商铺当前不可下单");
        }

        for (CartItem cartItem : cartItems) {
            if (!cartItem.getFood().getAvailable()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品「" + cartItem.getFood().getName() + "」已下架");
            }
            EventFood eventFood = eventFoodRepository.findByEventAndFood(event, cartItem.getFood())
                    .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "购物车包含不在当前 Event 中的菜品"));
            eventFood.reserve(cartItem.getQuantity());
            eventFoodRepository.save(eventFood);
        }

        BigDecimal total = cartItems.stream()
                .map(item -> item.getFood().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order(
                user,
                event,
                restaurant.getId(),
                restaurant.getName(),
                total,
                request.receiverName(),
                request.receiverPhone(),
                request.deliveryAddress(),
                request.remark()
        );
        for (CartItem cartItem : cartItems) {
            order.addItem(new OrderItem(
                    cartItem.getFood().getId(),
                    cartItem.getFood().getName(),
                    cartItem.getFood().getPrice(),
                    cartItem.getQuantity()
            ));
        }
        Order saved = orderRepository.save(order);
        cartItemRepository.deleteByUserAndEventAndFoodRestaurantId(user, event, restaurant.getId());
        return OrderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream().map(OrderResponse::from).toList();
    }

    private Restaurant resolveSingleRestaurant(List<CartItem> cartItems) {
        Restaurant restaurant = cartItems.get(0).getFood().getRestaurant();
        boolean hasMultipleRestaurants = cartItems.stream()
                .map(CartItem::getFood)
                .map(Food::getRestaurant)
                .map(Restaurant::getId)
                .anyMatch(id -> !id.equals(restaurant.getId()));
        if (hasMultipleRestaurants) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "购物车包含多个商铺的菜品，请选择同一个商铺的菜品下单");
        }
        return restaurant;
    }

    private List<CartItem> filterCartItemsForOrder(List<CartItem> cartItems, Long restaurantId) {
        if (restaurantId == null) {
            return cartItems;
        }
        return cartItems.stream()
                .filter(item -> item.getFood().getRestaurant().getId().equals(restaurantId))
                .toList();
    }
}
