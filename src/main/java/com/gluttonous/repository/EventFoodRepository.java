package com.gluttonous.repository;

import com.gluttonous.model.Event;
import com.gluttonous.model.EventFood;
import com.gluttonous.model.Food;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EventFoodRepository extends JpaRepository<EventFood, Long> {
    @EntityGraph(attributePaths = {"food", "food.restaurant", "event"})
    List<EventFood> findByEventOrderByFoodRestaurantIdAscFoodIdAsc(Event event);

    @EntityGraph(attributePaths = {"food", "food.restaurant", "event"})
    List<EventFood> findByEventAndFoodRestaurantIdOrderByFoodIdAsc(Event event, Long restaurantId);

    Optional<EventFood> findByEventAndFood(Event event, Food food);
    Optional<EventFood> findByEventIdAndFoodId(Long eventId, Long foodId);
    boolean existsByEventAndFoodRestaurantId(Event event, Long restaurantId);

    @Modifying
    @Query("delete from EventFood ef where ef.event = :event and ef.food.id not in :foodIds")
    void deleteByEventAndFoodIdNotIn(@Param("event") Event event, @Param("foodIds") Collection<Long> foodIds);

    @Modifying
    void deleteByEvent(Event event);
}
