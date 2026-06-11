package com.gluttonous.model;

import com.gluttonous.exception.BusinessException;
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
import jakarta.persistence.Version;
import org.springframework.http.HttpStatus;

@Entity
@Table(name = "event_foods", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "food_id"}))
public class EventFood {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id")
    private Event event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "food_id")
    private Food food;

    @Column
    private Integer quotaLimit;

    @Column(nullable = false)
    private int orderedQuantity;

    @Version
    @Column(nullable = false, columnDefinition = "bigint default 0")
    private long version;

    protected EventFood() {
    }

    public EventFood(Event event, Food food, Integer quotaLimit) {
        this.event = event;
        this.food = food;
        this.quotaLimit = quotaLimit;
        this.orderedQuantity = 0;
    }

    public Long getId() { return id; }
    public Event getEvent() { return event; }
    public Food getFood() { return food; }
    public Integer getQuotaLimit() { return quotaLimit; }
    public int getOrderedQuantity() { return orderedQuantity; }
    public long getVersion() { return version; }

    public int getRemainingQuota() {
        return quotaLimit == null ? Integer.MAX_VALUE : Math.max(0, quotaLimit - orderedQuantity);
    }

    public void updateQuotaLimit(Integer quotaLimit) {
        if (quotaLimit != null && quotaLimit < orderedQuantity) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品限额不能小于已预订数量");
        }
        this.quotaLimit = quotaLimit;
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "预订数量必须大于 0");
        }
        if (quotaLimit != null && orderedQuantity + quantity > quotaLimit) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品「" + food.getName() + "」已超过本次 Event 限额");
        }
        this.orderedQuantity += quantity;
    }
}
