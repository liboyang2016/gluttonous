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

import java.math.BigDecimal;

@Entity
@Table(name = "foods")
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private FoodCategory category;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 255)
    private String description;

    @Column(length = 500)
    private String imageUrl;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Boolean available;

    protected Food() {
    }

    public Food(Restaurant restaurant, String name, String description, BigDecimal price) {
        this.restaurant = restaurant;
        this.name = name;
        this.description = description;
        this.imageUrl = null;
        this.price = price;
        this.available = true;
    }

    public Food(Restaurant restaurant, FoodCategory category, String name, String description, String imageUrl, BigDecimal price, Boolean available) {
        this.restaurant = restaurant;
        this.category = category;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.available = available == null || available;
    }

    public Long getId() { return id; }
    public Restaurant getRestaurant() { return restaurant; }
    public FoodCategory getCategory() { return category; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public BigDecimal getPrice() { return price; }
    public Boolean getAvailable() { return available; }

    public void update(FoodCategory category, String name, String description, String imageUrl, BigDecimal price, Boolean available) {
        this.category = category;
        this.name = name;
        this.description = description;
        this.imageUrl = imageUrl;
        this.price = price;
        this.available = available == null || available;
    }
}
