package com.gluttonous.repository;

import com.gluttonous.model.Event;
import com.gluttonous.model.EventStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Collection;

public interface EventRepository extends JpaRepository<Event, Long> {
    Page<Event> findAllByOrderByEventDateDescIdDesc(Pageable pageable);
    Optional<Event> findFirstByStatusOrderByEventDateDescIdDesc(EventStatus status);
    Optional<Event> findFirstByStatusInOrderByEventDateDescIdDesc(Collection<EventStatus> statuses);
    boolean existsByStatus(EventStatus status);
}
