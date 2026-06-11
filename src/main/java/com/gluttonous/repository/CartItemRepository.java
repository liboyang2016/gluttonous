package com.gluttonous.repository;

import com.gluttonous.model.CartItem;
import com.gluttonous.model.Event;
import com.gluttonous.model.Food;
import com.gluttonous.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    List<CartItem> findByUserAndEvent(User user, Event event);
    Optional<CartItem> findByUserAndFood(User user, Food food);
    Optional<CartItem> findByUserAndEventAndFood(User user, Event event, Food food);
    void deleteByUserAndFoodId(User user, Long foodId);
    void deleteByUserAndEventAndFoodId(User user, Event event, Long foodId);
    void deleteByUser(User user);

    @Modifying
    @Query("delete from CartItem c where c.food.id = :foodId")
    void deleteByFoodId(@Param("foodId") Long foodId);

    @Modifying
    @Query("delete from CartItem c where c.food.restaurant.id = :restaurantId")
    void deleteByFoodRestaurantId(@Param("restaurantId") Long restaurantId);

    @Modifying
    @Query("delete from CartItem c where c.user = :user and c.food.restaurant.id = :restaurantId")
    void deleteByUserAndFoodRestaurantId(@Param("user") User user, @Param("restaurantId") Long restaurantId);

    @Modifying
    @Query("delete from CartItem c where c.user = :user and c.event = :event and c.food.restaurant.id = :restaurantId")
    void deleteByUserAndEventAndFoodRestaurantId(@Param("user") User user, @Param("event") Event event, @Param("restaurantId") Long restaurantId);
}
