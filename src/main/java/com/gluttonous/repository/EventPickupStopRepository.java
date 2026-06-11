package com.gluttonous.repository;

import com.gluttonous.model.Event;
import com.gluttonous.model.EventPickupStop;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventPickupStopRepository extends JpaRepository<EventPickupStop, Long> {
    @EntityGraph(attributePaths = "pickupAddress")
    List<EventPickupStop> findByEventOrderByStopNumberAsc(Event event);
    void deleteByEvent(Event event);
}
