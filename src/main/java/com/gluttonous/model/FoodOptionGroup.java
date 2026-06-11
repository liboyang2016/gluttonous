package com.gluttonous.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "food_option_groups")
public class FoodOptionGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_id")
    private Food food;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false)
    private Boolean required;

    @Column(nullable = false)
    private Integer minSelect;

    @Column(nullable = false)
    private Integer maxSelect;

    @Column(nullable = false)
    private Integer displayOrder;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC, id ASC")
    private List<FoodOption> options = new ArrayList<>();

    protected FoodOptionGroup() {
    }

    public FoodOptionGroup(Food food, String name, Boolean required, Integer minSelect, Integer maxSelect, Integer displayOrder, Boolean active) {
        this.food = food;
        this.name = name;
        this.required = required != null && required;
        this.minSelect = minSelect == null ? (this.required ? 1 : 0) : minSelect;
        this.maxSelect = maxSelect == null ? 1 : maxSelect;
        this.displayOrder = displayOrder == null ? 0 : displayOrder;
        this.active = active == null || active;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    public Long getId() { return id; }
    public Food getFood() { return food; }
    public String getName() { return name; }
    public Boolean getRequired() { return required; }
    public Integer getMinSelect() { return minSelect; }
    public Integer getMaxSelect() { return maxSelect; }
    public Integer getDisplayOrder() { return displayOrder; }
    public Boolean getActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<FoodOption> getOptions() { return options; }

    public void update(String name, Boolean required, Integer minSelect, Integer maxSelect, Integer displayOrder, Boolean active) {
        this.name = name;
        this.required = required != null && required;
        this.minSelect = minSelect == null ? (this.required ? 1 : 0) : minSelect;
        this.maxSelect = maxSelect == null ? 1 : maxSelect;
        this.displayOrder = displayOrder == null ? 0 : displayOrder;
        this.active = active == null || active;
        this.updatedAt = LocalDateTime.now();
    }
}
