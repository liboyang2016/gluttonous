package com.gluttonous.service;

import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.Food;
import com.gluttonous.model.FoodCategory;
import com.gluttonous.model.FoodOption;
import com.gluttonous.model.FoodOptionGroup;
import com.gluttonous.model.Order;
import com.gluttonous.model.Restaurant;
import com.gluttonous.model.RestaurantStatus;
import com.gluttonous.repository.CartItemRepository;
import com.gluttonous.repository.FoodCategoryRepository;
import com.gluttonous.repository.FoodOptionGroupRepository;
import com.gluttonous.repository.FoodRepository;
import com.gluttonous.repository.OrderRepository;
import com.gluttonous.repository.RestaurantRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AdminCatalogService {
    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;
    private final FoodCategoryRepository foodCategoryRepository;
    private final FoodOptionGroupRepository foodOptionGroupRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    public AdminCatalogService(
            RestaurantRepository restaurantRepository,
            FoodRepository foodRepository,
            FoodCategoryRepository foodCategoryRepository,
            FoodOptionGroupRepository foodOptionGroupRepository,
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository
    ) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
        this.foodCategoryRepository = foodCategoryRepository;
        this.foodOptionGroupRepository = foodOptionGroupRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public Page<Restaurant> listRestaurants(int page, int size) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.max(1, Math.min(size, 100));
        return restaurantRepository.findAllByOrderByIdDesc(PageRequest.of(pageNumber, pageSize));
    }

    @Transactional(readOnly = true)
    public Page<Restaurant> listRestaurants(int page, int size, String status) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.max(1, Math.min(size, 100));
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status)) {
            return restaurantRepository.findAllByOrderByIdDesc(PageRequest.of(pageNumber, pageSize));
        }
        return restaurantRepository.findByStatusOrderByIdDesc(parseStatus(status), PageRequest.of(pageNumber, pageSize));
    }

    @Transactional(readOnly = true)
    public List<Restaurant> listRestaurants() {
        return listRestaurants(0, 100).getContent();
    }

    @Transactional(readOnly = true)
    public Page<Order> listOrders(int page, int size) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.max(1, Math.min(size, 100));
        return orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(pageNumber, pageSize));
    }

    @Transactional
    public Restaurant addRestaurant(
            String name,
            String description,
            String logoUrl,
            String coverUrl,
            BigDecimal rating,
            Integer monthlySales,
            String announcement,
            String businessHours,
            String status,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            String phone
    ) {
        validateText(name, "餐厅名称不能为空");
        validateText(description, "餐厅描述不能为空");
        if (rating == null || rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(new BigDecimal("5.0")) > 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "评分必须在 0 到 5 之间");
        }
        return restaurantRepository.save(new Restaurant(
                name.trim(),
                description.trim(),
                trimToNull(logoUrl),
                trimToNull(coverUrl),
                rating,
                monthlySales,
                trimToNull(announcement),
                trimToNull(businessHours),
                parseStatus(status),
                trimToNull(address),
                latitude,
                longitude,
                trimToNull(phone)
        ));
    }

    @Transactional
    public Restaurant addRestaurant(String name, String description, BigDecimal rating, String ignoredLegacyValue) {
        return addRestaurant(
                name,
                description,
                null,
                null,
                rating,
                0,
                null,
                null,
                RestaurantStatus.OPEN.name(),
                null,
                null,
                null,
                null
        );
    }

    @Transactional
    public Restaurant updateRestaurant(
            Long restaurantId,
            String name,
            String description,
            String logoUrl,
            String coverUrl,
            BigDecimal rating,
            Integer monthlySales,
            String announcement,
            String businessHours,
            String status,
            String address,
            BigDecimal latitude,
            BigDecimal longitude,
            String phone
    ) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在"));
        validateText(name, "餐厅名称不能为空");
        validateText(description, "餐厅描述不能为空");
        if (rating == null || rating.compareTo(BigDecimal.ZERO) < 0 || rating.compareTo(new BigDecimal("5.0")) > 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "评分必须在 0 到 5 之间");
        }
        restaurant.update(
                name.trim(),
                description.trim(),
                trimToNull(logoUrl),
                trimToNull(coverUrl),
                rating,
                monthlySales,
                trimToNull(announcement),
                trimToNull(businessHours),
                parseStatus(status),
                trimToNull(address),
                latitude,
                longitude,
                trimToNull(phone)
        );
        return restaurantRepository.save(restaurant);
    }

    @Transactional
    public void deleteRestaurant(Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在"));
        cartItemRepository.deleteByFoodRestaurantId(restaurant.getId());
        restaurant.markDeleted();
        restaurantRepository.save(restaurant);
    }

    @Transactional(readOnly = true)
    public List<Food> listFoods(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在");
        }
        return foodRepository.findByRestaurantId(restaurantId);
    }

    @Transactional(readOnly = true)
    public List<FoodCategory> listCategories(Long restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在");
        }
        return foodCategoryRepository.findByRestaurantIdOrderByDisplayOrderAscIdAsc(restaurantId);
    }

    @Transactional
    public FoodCategory addCategory(Long restaurantId, String name, Integer displayOrder, Boolean active) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在"));
        validateText(name, "分类名称不能为空");
        return foodCategoryRepository.save(new FoodCategory(restaurant, name.trim(), displayOrder, active));
    }

    @Transactional
    public FoodCategory updateCategory(Long categoryId, String name, Integer displayOrder, Boolean active) {
        FoodCategory category = foodCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "分类不存在"));
        validateText(name, "分类名称不能为空");
        category.update(name.trim(), displayOrder, active);
        return foodCategoryRepository.save(category);
    }

    @Transactional
    public Food addFood(Long restaurantId, Long categoryId, String name, String description, String imageUrl, BigDecimal price, Boolean available) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "餐厅不存在"));
        validateText(name, "菜品名称不能为空");
        validateText(imageUrl, "菜品图片 URL 不能为空");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品价格必须大于 0");
        }
        FoodCategory category = resolveCategory(restaurantId, categoryId);
        return foodRepository.save(new Food(restaurant, category, name.trim(), trimToNull(description), imageUrl.trim(), price, available));
    }

    @Transactional
    public Food addFood(Long restaurantId, String name, String description, BigDecimal price) {
        return addFood(restaurantId, null, name, description, "https://picsum.photos/seed/gluttonous-food/600/400", price, true);
    }

    @Transactional
    public Food updateFood(Long foodId, Long categoryId, String name, String description, String imageUrl, BigDecimal price, Boolean available) {
        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "菜品不存在"));
        validateText(name, "菜品名称不能为空");
        validateText(imageUrl, "菜品图片 URL 不能为空");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "菜品价格必须大于 0");
        }
        FoodCategory category = resolveCategory(food.getRestaurant().getId(), categoryId);
        food.update(category, name.trim(), trimToNull(description), imageUrl.trim(), price, available);
        return foodRepository.save(food);
    }

    @Transactional
    public void deleteFood(Long foodId) {
        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "菜品不存在"));
        cartItemRepository.deleteByFoodId(food.getId());
        foodOptionGroupRepository.deleteAll(foodOptionGroupRepository.findByFoodIdOrderByDisplayOrderAscIdAsc(food.getId()));
        foodRepository.delete(food);
    }

    @Transactional(readOnly = true)
    public List<FoodOptionGroup> listOptionGroups(Long foodId) {
        if (!foodRepository.existsById(foodId)) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "菜品不存在");
        }
        return foodOptionGroupRepository.findByFoodIdOrderByDisplayOrderAscIdAsc(foodId);
    }

    @Transactional
    public FoodOptionGroup saveOptionGroup(
            Long foodId,
            Long groupId,
            String name,
            Boolean required,
            Integer minSelect,
            Integer maxSelect,
            Integer displayOrder,
            Boolean active,
            List<com.gluttonous.dto.FoodOptionRequest> options
    ) {
        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "菜品不存在"));
        validateText(name, "规格组名称不能为空");
        validateSelectRange(required, minSelect, maxSelect);

        FoodOptionGroup group;
        if (groupId == null) {
            group = new FoodOptionGroup(food, name.trim(), required, minSelect, maxSelect, displayOrder, active);
        } else {
            group = foodOptionGroupRepository.findById(groupId)
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "规格组不存在"));
            if (!group.getFood().getId().equals(foodId)) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "规格组不属于当前菜品");
            }
            group.update(name.trim(), required, minSelect, maxSelect, displayOrder, active);
            group.getOptions().clear();
        }

        if (options != null) {
            for (com.gluttonous.dto.FoodOptionRequest option : options) {
                validateText(option.name(), "规格选项名称不能为空");
                group.getOptions().add(new FoodOption(
                        group,
                        option.name().trim(),
                        option.priceDelta(),
                        option.displayOrder(),
                        option.active()
                ));
            }
        }
        return foodOptionGroupRepository.save(group);
    }

    @Transactional
    public void deleteOptionGroup(Long groupId) {
        FoodOptionGroup group = foodOptionGroupRepository.findById(groupId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "规格组不存在"));
        foodOptionGroupRepository.delete(group);
    }

    private void validateText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private RestaurantStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return RestaurantStatus.OPEN;
        }
        try {
            return RestaurantStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "餐厅状态不合法");
        }
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private FoodCategory resolveCategory(Long restaurantId, Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        FoodCategory category = foodCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "分类不存在"));
        if (!category.getRestaurant().getId().equals(restaurantId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "分类不属于当前商铺");
        }
        return category;
    }

    private void validateSelectRange(Boolean required, Integer minSelect, Integer maxSelect) {
        int min = minSelect == null ? (Boolean.TRUE.equals(required) ? 1 : 0) : minSelect;
        int max = maxSelect == null ? 1 : maxSelect;
        if (min < 0 || max < 1 || min > max) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "规格选择数量范围不合法");
        }
    }
}
