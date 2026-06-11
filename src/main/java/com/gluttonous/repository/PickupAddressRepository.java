package com.gluttonous.repository;

import com.gluttonous.model.PickupAddress;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PickupAddressRepository extends JpaRepository<PickupAddress, Long> {
    Optional<PickupAddress> findByAddressIgnoreCase(String address);
    List<PickupAddress> findByAddressContainingIgnoreCaseOrderByUpdatedAtDesc(String address, Pageable pageable);
    List<PickupAddress> findAllByOrderByUpdatedAtDesc(Pageable pageable);
}
