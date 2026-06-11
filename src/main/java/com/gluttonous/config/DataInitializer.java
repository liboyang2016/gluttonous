package com.gluttonous.config;

import com.gluttonous.model.Food;
import com.gluttonous.model.Restaurant;
import com.gluttonous.model.RestaurantStatus;
import com.gluttonous.repository.FoodRepository;
import com.gluttonous.repository.RestaurantRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {
    private final RestaurantRepository restaurantRepository;
    private final FoodRepository foodRepository;

    public DataInitializer(RestaurantRepository restaurantRepository, FoodRepository foodRepository) {
        this.restaurantRepository = restaurantRepository;
        this.foodRepository = foodRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (restaurantRepository.count() > 0) {
            return;
        }

        Restaurant rice = restaurantRepository.save(new Restaurant(
                "饭团优选",
                "家常菜、盖饭、炒菜",
                "https://dummyimage.com/160x160/f97316/ffffff&text=Rice",
                "https://dummyimage.com/720x300/fb923c/ffffff&text=FanTuan+Rice",
                new BigDecimal("4.8"),
                1280,
                "新用户下单立减，工作日午餐高峰请提前下单。",
                "09:30-21:30",
                RestaurantStatus.OPEN,
                "幸福路 88 号饭团广场 1 层",
                new BigDecimal("39.904200"),
                new BigDecimal("116.407400"),
                "13800138001"
        ));
        Restaurant porridge = restaurantRepository.save(new Restaurant(
                "暖心粥铺",
                "粥、包子、小吃",
                "https://dummyimage.com/160x160/22c55e/ffffff&text=Porridge",
                "https://dummyimage.com/720x300/86efac/14532d&text=Warm+Porridge",
                new BigDecimal("4.7"),
                960,
                "早餐粥品每日现熬，售完即止。",
                "07:00-20:00",
                RestaurantStatus.OPEN,
                "朝阳南街 18 号",
                new BigDecimal("39.914200"),
                new BigDecimal("116.417400"),
                "13800138002"
        ));
        Restaurant barbecue = restaurantRepository.save(new Restaurant(
                "深夜烧烤",
                "烧烤、炸串、饮料",
                "https://dummyimage.com/160x160/ef4444/ffffff&text=BBQ",
                "https://dummyimage.com/720x300/fca5a5/7f1d1d&text=Night+BBQ",
                new BigDecimal("4.6"),
                1880,
                "夜宵时段配送较忙，建议提前下单。",
                "17:00-02:00",
                RestaurantStatus.OPEN,
                "星光夜市 C 区 12 号",
                new BigDecimal("39.894200"),
                new BigDecimal("116.397400"),
                "13800138003"
        ));

        foodRepository.save(new Food(rice, null, "黄焖鸡米饭", "鸡肉鲜嫩，汤汁浓郁", "https://picsum.photos/seed/huangmenji/600/400", new BigDecimal("23.80"), true));
        foodRepository.save(new Food(rice, null, "番茄牛腩饭", "酸甜番茄配软烂牛腩", "https://picsum.photos/seed/fanqieniunan/600/400", new BigDecimal("29.90"), true));
        foodRepository.save(new Food(rice, null, "鱼香肉丝盖饭", "经典川味下饭菜", "https://picsum.photos/seed/yuxiangrousi/600/400", new BigDecimal("21.50"), true));
        foodRepository.save(new Food(porridge, null, "皮蛋瘦肉粥", "暖胃清淡，营养均衡", "https://picsum.photos/seed/pidanzhou/600/400", new BigDecimal("15.00"), true));
        foodRepository.save(new Food(porridge, null, "鲜肉小笼包", "一笼 8 个，汤汁饱满", "https://picsum.photos/seed/xiaolongbao/600/400", new BigDecimal("18.00"), true));
        foodRepository.save(new Food(barbecue, null, "羊肉串", "一份 5 串", "https://picsum.photos/seed/yangrouchuan/600/400", new BigDecimal("22.00"), true));
        foodRepository.save(new Food(barbecue, null, "烤鸡翅", "一份 4 个", "https://picsum.photos/seed/kaojichi/600/400", new BigDecimal("26.00"), true));
    }
}
