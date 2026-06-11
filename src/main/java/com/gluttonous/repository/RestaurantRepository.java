package com.gluttonous.repository;

import com.gluttonous.model.Restaurant;
import com.gluttonous.model.RestaurantStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByStatusInAndIdGreaterThanOrderByIdAsc(Collection<RestaurantStatus> statuses, Long id, Pageable pageable);
    Page<Restaurant> findAllByOrderByIdDesc(Pageable pageable);
    Page<Restaurant> findByStatusOrderByIdDesc(RestaurantStatus status, Pageable pageable);
}
