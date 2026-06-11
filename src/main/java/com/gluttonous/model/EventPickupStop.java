package com.gluttonous.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(
        name = "event_pickup_stops",
        uniqueConstraints = @UniqueConstraint(name = "uk_event_pickup_stop_number", columnNames = {"event_id", "stop_number"})
)
public class EventPickupStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pickup_address_id")
    private PickupAddress pickupAddress;

    @Column(name = "stop_number", nullable = false)
    private Integer stopNumber;

    @Column(nullable = false)
    private LocalTime estimatedArrivalTime;

    @Column(nullable = false)
    private Integer estimatedStayMinutes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected EventPickupStop() {
    }

    public EventPickupStop(Event event, PickupAddress pickupAddress, Integer stopNumber, LocalTime estimatedArrivalTime, Integer estimatedStayMinutes) {
        this.event = event;
        this.pickupAddress = pickupAddress;
        this.stopNumber = stopNumber;
        this.estimatedArrivalTime = estimatedArrivalTime;
        this.estimatedStayMinutes = estimatedStayMinutes;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public PickupAddress getPickupAddress() { return pickupAddress; }
    public Integer getStopNumber() { return stopNumber; }
    public LocalTime getEstimatedArrivalTime() { return estimatedArrivalTime; }
    public Integer getEstimatedStayMinutes() { return estimatedStayMinutes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
