package com.gluttonous.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(length = 512)
    private String logoUrl;

    @Column(length = 512)
    private String coverUrl;

    @Column(nullable = false, precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(nullable = false)
    private Integer monthlySales;

    @Column(length = 500)
    private String announcement;

    @Column(length = 120)
    private String businessHours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RestaurantStatus status;

    @Column(length = 255)
    private String address;

    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(length = 32)
    private String phone;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Restaurant() {
    }

    public Restaurant(String name, String description, BigDecimal rating) {
        this(
                name,
                description,
                null,
                null,
                rating,
                0,
                null,
                null,
                RestaurantStatus.OPEN,
                null,
                null,
                null,
                null
        );
    }

    public Restaurant(
            String name,
            String description,
            String logoUrl,
            String coverUrl,
            BigDecimal rating,
            Integer monthlySales,
            String announcement,
            String businessHours,
            RestaurantStatus status,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            String phone
    ) {
        this.name = name;
        this.description = description;
        this.logoUrl = logoUrl;
        this.coverUrl = coverUrl;
        this.rating = rating;
        this.monthlySales = monthlySales == null ? 0 : monthlySales;
        this.announcement = announcement;
        this.businessHours = businessHours;
        this.status = status == null ? RestaurantStatus.OPEN : status;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.phone = phone;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLogoUrl() { return logoUrl; }
    public String getCoverUrl() { return coverUrl; }
    public BigDecimal getRating() { return rating; }
    public Integer getMonthlySales() { return monthlySales; }
    public String getAnnouncement() { return announcement; }
    public String getBusinessHours() { return businessHours; }
    public RestaurantStatus getStatus() { return status; }
    public String getAddress() { return address; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public String getPhone() { return phone; }

    /**
     * @deprecated Restaurants no longer have delivery time. This method only keeps
     * legacy local console code compiling while callers are migrated away from it.
     */
    @Deprecated(forRemoval = true)
    public String getDeliveryTime() { return ""; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void markDeleted() {
        this.status = RestaurantStatus.DELETED;
        this.updatedAt = LocalDateTime.now();
    }

    public void update(
            String name,
            String description,
            String logoUrl,
            String coverUrl,
            BigDecimal rating,
            Integer monthlySales,
            String announcement,
            String businessHours,
            RestaurantStatus status,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            String phone
    ) {
        this.name = name;
        this.description = description;
        this.logoUrl = logoUrl;
        this.coverUrl = coverUrl;
        this.rating = rating;
        this.monthlySales = monthlySales == null ? 0 : monthlySales;
        this.announcement = announcement;
        this.businessHours = businessHours;
        this.status = status == null ? RestaurantStatus.OPEN : status;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.phone = phone;
        this.updatedAt = LocalDateTime.now();
    }

    public RestaurantStatus getEffectiveStatus() {
        return status == null ? RestaurantStatus.OPEN : status;
    }

    public boolean isAvailableForOrder() {
        return getEffectiveStatus() == RestaurantStatus.OPEN;
    }
}
