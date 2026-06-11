package com.gluttonous.service;

import com.gluttonous.dto.AddCartItemRequest;
import com.gluttonous.dto.CartResponse;
import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.CartItem;
import com.gluttonous.model.Event;
import com.gluttonous.model.EventFood;
import com.gluttonous.model.Food;
import com.gluttonous.model.User;
import com.gluttonous.repository.CartItemRepository;
import com.gluttonous.repository.FoodRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final FoodRepository foodRepository;
    private final EventService eventService;

    public CartService(CartItemRepository cartItemRepository, FoodRepository foodRepository, EventService eventService) {
        this.cartItemRepository = cartItemRepository;
        this.foodRepository = foodRepository;
        this.eventService = eventService;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(User user, Long eventId) {
        Event event = eventService.resolveUserVisibleEvent(eventId);
        return CartResponse.from(cartItemRepository.findByUserAndEvent(user, event));
    }

    @Transactional
    public CartResponse addItem(User user, AddCartItemRequest request) {
        Event event = eventService.resolveUserVisibleEvent(request.eventId());
        if (!event.isReservable()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "当前 Event 暂不可预订");
        }
        Food food = foodRepository.findById(request.foodId())
                .filter(Food::getAvailable)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "菜品不存在或已下架"));
        EventFood eventFood = eventService.requireEventFood(event, food);
        if (!food.getRestaurant().isAvailableForOrder()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "商铺当前不可下单");
        }
        CartItem item = cartItemRepository.findByUserAndEventAndFood(user, event, food)
                .map(existing -> {
                    if (eventFood.getRemainingQuota() < existing.getQuantity() + request.quantity()) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品「" + food.getName() + "」已超过本次 Event 限额");
                    }
                    existing.increase(request.quantity());
                    return existing;
                })
                .orElseGet(() -> {
                    if (eventFood.getRemainingQuota() < request.quantity()) {
                        throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品「" + food.getName() + "」已超过本次 Event 限额");
                    }
                    return new CartItem(user, event, food, request.quantity());
                });
        cartItemRepository.save(item);
        return getCart(user, event.getId());
    }

    @Transactional
    public void removeItem(User user, Long eventId, Long foodId) {
        Event event = eventService.resolveUserVisibleEvent(eventId);
        cartItemRepository.deleteByUserAndEventAndFoodId(user, event, foodId);
    }
}
