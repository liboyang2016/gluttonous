package com.gluttonous.controller;

import com.gluttonous.dto.CreateFoodRequest;
import com.gluttonous.dto.CreateRestaurantRequest;
import com.gluttonous.dto.FoodCategoryRequest;
import com.gluttonous.dto.FoodCategoryResponse;
import com.gluttonous.dto.FoodOptionGroupRequest;
import com.gluttonous.dto.FoodOptionGroupResponse;
import com.gluttonous.dto.FoodResponse;
import com.gluttonous.dto.OrderResponse;
import com.gluttonous.dto.PageResponse;
import com.gluttonous.dto.RestaurantResponse;
import com.gluttonous.model.User;
import com.gluttonous.service.AdminCatalogService;
import com.gluttonous.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminCatalogController {
    private final AuthService authService;
    private final AdminCatalogService adminCatalogService;

    public AdminCatalogController(AuthService authService, AdminCatalogService adminCatalogService) {
        this.authService = authService;
        this.adminCatalogService = adminCatalogService;
    }

    @GetMapping("/restaurants")
    public PageResponse<RestaurantResponse> listRestaurants(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "status", defaultValue = "OPEN") String status
    ) {
        requireAdmin(authorization);
        return PageResponse.from(adminCatalogService.listRestaurants(page, size, status).map(RestaurantResponse::from));
    }

    @GetMapping("/orders")
    public PageResponse<OrderResponse> listOrders(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        requireAdmin(authorization);
        return PageResponse.from(adminCatalogService.listOrders(page, size).map(OrderResponse::from));
    }

    @PostMapping("/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    public RestaurantResponse addRestaurant(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CreateRestaurantRequest request
    ) {
        requireAdmin(authorization);
        return RestaurantResponse.from(adminCatalogService.addRestaurant(
                request.name(),
                request.description(),
                request.logoUrl(),
                request.coverUrl(),
                request.rating(),
                request.monthlySales(),
                request.announcement(),
                request.businessHours(),
                request.status(),
                request.address(),
                request.latitude(),
                request.longitude(),
                request.phone()
        ));
    }

    @PutMapping("/restaurants/{restaurantId}")
    public RestaurantResponse updateRestaurant(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long restaurantId,
            @Valid @RequestBody CreateRestaurantRequest request
    ) {
        requireAdmin(authorization);
        return RestaurantResponse.from(adminCatalogService.updateRestaurant(
                restaurantId,
                request.name(),
                request.description(),
                request.logoUrl(),
                request.coverUrl(),
                request.rating(),
                request.monthlySales(),
                request.announcement(),
                request.businessHours(),
                request.status(),
                request.address(),
                request.latitude(),
                request.longitude(),
                request.phone()
        ));
    }

    @DeleteMapping("/restaurants/{restaurantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRestaurant(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long restaurantId
    ) {
        requireAdmin(authorization);
        adminCatalogService.deleteRestaurant(restaurantId);
    }

    @GetMapping("/restaurants/{restaurantId}/foods")
    public List<FoodResponse> listFoods(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long restaurantId
    ) {
        requireAdmin(authorization);
        return adminCatalogService.listFoods(restaurantId).stream().map(FoodResponse::from).toList();
    }

    @GetMapping("/restaurants/{restaurantId}/categories")
    public List<FoodCategoryResponse> listCategories(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long restaurantId
    ) {
        requireAdmin(authorization);
        return adminCatalogService.listCategories(restaurantId).stream().map(FoodCategoryResponse::from).toList();
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodCategoryResponse addCategory(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody FoodCategoryRequest request
    ) {
        requireAdmin(authorization);
        return FoodCategoryResponse.from(adminCatalogService.addCategory(
                request.restaurantId(),
                request.name(),
                request.displayOrder(),
                request.active()
        ));
    }

    @PutMapping("/categories/{categoryId}")
    public FoodCategoryResponse updateCategory(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long categoryId,
            @Valid @RequestBody FoodCategoryRequest request
    ) {
        requireAdmin(authorization);
        return FoodCategoryResponse.from(adminCatalogService.updateCategory(
                categoryId,
                request.name(),
                request.displayOrder(),
                request.active()
        ));
    }

    @PostMapping("/foods")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodResponse addFood(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CreateFoodRequest request
    ) {
        requireAdmin(authorization);
        return FoodResponse.from(adminCatalogService.addFood(
                request.restaurantId(),
                request.categoryId(),
                request.name(),
                request.description(),
                request.imageUrl(),
                request.price(),
                request.available()
        ));
    }

    @PutMapping("/foods/{foodId}")
    public FoodResponse updateFood(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long foodId,
            @Valid @RequestBody CreateFoodRequest request
    ) {
        requireAdmin(authorization);
        return FoodResponse.from(adminCatalogService.updateFood(
                foodId,
                request.categoryId(),
                request.name(),
                request.description(),
                request.imageUrl(),
                request.price(),
                request.available()
        ));
    }

    @GetMapping("/foods/{foodId}/option-groups")
    public List<FoodOptionGroupResponse> listOptionGroups(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long foodId
    ) {
        requireAdmin(authorization);
        return adminCatalogService.listOptionGroups(foodId).stream().map(FoodOptionGroupResponse::from).toList();
    }

    @PostMapping("/option-groups")
    @ResponseStatus(HttpStatus.CREATED)
    public FoodOptionGroupResponse addOptionGroup(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody FoodOptionGroupRequest request
    ) {
        requireAdmin(authorization);
        return FoodOptionGroupResponse.from(adminCatalogService.saveOptionGroup(
                request.foodId(),
                null,
                request.name(),
                request.required(),
                request.minSelect(),
                request.maxSelect(),
                request.displayOrder(),
                request.active(),
                request.options()
        ));
    }

    @PutMapping("/option-groups/{groupId}")
    public FoodOptionGroupResponse updateOptionGroup(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long groupId,
            @Valid @RequestBody FoodOptionGroupRequest request
    ) {
        requireAdmin(authorization);
        return FoodOptionGroupResponse.from(adminCatalogService.saveOptionGroup(
                request.foodId(),
                groupId,
                request.name(),
                request.required(),
                request.minSelect(),
                request.maxSelect(),
                request.displayOrder(),
                request.active(),
                request.options()
        ));
    }

    @DeleteMapping("/option-groups/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOptionGroup(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long groupId
    ) {
        requireAdmin(authorization);
        adminCatalogService.deleteOptionGroup(groupId);
    }

    @DeleteMapping("/foods/{foodId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFood(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long foodId
    ) {
        requireAdmin(authorization);
        adminCatalogService.deleteFood(foodId);
    }

    private User requireAdmin(String authorization) {
        return authService.requireAdmin(authorization);
    }
}
