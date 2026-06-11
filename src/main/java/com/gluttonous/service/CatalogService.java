package com.gluttonous.service;

import com.gluttonous.dto.CursorPageResponse;
import com.gluttonous.dto.FoodResponse;
import com.gluttonous.dto.RestaurantResponse;
import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.Event;
import com.gluttonous.model.EventFood;
import com.gluttonous.model.Restaurant;
import com.gluttonous.model.RestaurantStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CatalogService {
    private final EventService eventService;

    public CatalogService(EventService eventService) {
        this.eventService = eventService;
    }

    @Transactional(readOnly = true)
    public CursorPageResponse<RestaurantResponse> listRestaurants(Long eventId, Long cursor, int size) {
        int pageSize = Math.max(1, Math.min(size, 50));
        Event event = eventService.resolveUserVisibleEvent(eventId);
        List<EventFood> eventFoods = eventService.listEventFoods(event.getId());
        Map<Long, Restaurant> restaurantById = new LinkedHashMap<>();
        eventFoods.stream()
                .filter(eventFood -> eventFood.getFood().getAvailable())
                .map(EventFood::getFood)
                .map(food -> food.getRestaurant())
                .filter(restaurant -> restaurant.getEffectiveStatus() == RestaurantStatus.OPEN || restaurant.getEffectiveStatus() == RestaurantStatus.CLOSED)
                .filter(restaurant -> restaurant.getId() > (cursor == null ? 0L : cursor))
                .sorted(Comparator.comparing(Restaurant::getId))
                .forEach(restaurant -> restaurantById.putIfAbsent(restaurant.getId(), restaurant));
        List<Restaurant> restaurants = restaurantById.values().stream().limit(pageSize + 1L).toList();
        boolean hasMore = restaurants.size() > pageSize;
        List<Restaurant> currentItems = hasMore ? restaurants.subList(0, pageSize) : restaurants;
        Long nextCursor = currentItems.isEmpty() ? null : currentItems.get(currentItems.size() - 1).getId();
        return new CursorPageResponse<>(currentItems.stream().map(RestaurantResponse::from).toList(), nextCursor, hasMore);
    }

    @Transactional(readOnly = true)
    public List<FoodResponse> listFoods(Long eventId, Long restaurantId) {
        Event event = eventService.resolveUserVisibleEvent(eventId);
        List<EventFood> eventFoods = eventService.listEventFoodsByRestaurant(event, restaurantId);
        if (eventFoods.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在");
        }
        Restaurant restaurant = eventFoods.get(0).getFood().getRestaurant();
        if (restaurant.getEffectiveStatus() == RestaurantStatus.DELETED || restaurant.getEffectiveStatus() == RestaurantStatus.SUSPENDED) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在");
        }
        return eventFoods.stream()
                .filter(eventFood -> eventFood.getFood().getAvailable())
                .map(FoodResponse::from)
                .toList();
    }
}
