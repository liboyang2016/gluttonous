package com.gluttonous.controller;

import com.gluttonous.dto.CursorPageResponse;
import com.gluttonous.dto.FoodResponse;
import com.gluttonous.dto.RestaurantResponse;
import com.gluttonous.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/restaurants")
    public CursorPageResponse<RestaurantResponse> listRestaurants(
            @RequestParam(value = "eventId", required = false) Long eventId,
            @RequestParam(value = "cursor", required = false) Long cursor,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        return catalogService.listRestaurants(eventId, cursor, size);
    }

    @GetMapping("/restaurants/{restaurantId}/foods")
    public List<FoodResponse> listFoods(
            @RequestParam(value = "eventId", required = false) Long eventId,
            @PathVariable Long restaurantId
    ) {
        return catalogService.listFoods(eventId, restaurantId);
    }
}
