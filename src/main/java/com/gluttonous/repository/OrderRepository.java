package com.gluttonous.repository;

import com.gluttonous.model.Order;
import com.gluttonous.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    @EntityGraph(attributePaths = {"items", "event"})
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
