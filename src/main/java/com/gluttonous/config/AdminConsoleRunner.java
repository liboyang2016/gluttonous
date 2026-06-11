package com.gluttonous.config;

import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.Food;
import com.gluttonous.model.Restaurant;
import com.gluttonous.service.AdminCatalogService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

@Component
@ConditionalOnProperty(name = "app.admin.console.enabled", havingValue = "true")
public class AdminConsoleRunner implements ApplicationRunner {
    private final AdminCatalogService adminCatalogService;

    public AdminConsoleRunner(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @Override
    public void run(ApplicationArguments args) {
        Thread consoleThread = new Thread(this::runConsole, "admin-console");
        consoleThread.setDaemon(true);
        consoleThread.start();
    }

    private void runConsole() {
        printHelp();
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("admin> ");
                String line = scanner.nextLine();
                if (line == null || line.isBlank()) {
                    continue;
                }
                String command = line.trim();
                if ("exit".equalsIgnoreCase(command) || "quit".equalsIgnoreCase(command)) {
                    System.out.println("管理员控制台已退出，后端服务仍在运行。");
                    return;
                }
                handle(command);
            }
        } catch (NoSuchElementException | IllegalStateException ex) {
            System.out.println("管理员控制台输入流已关闭。");
        }
    }

    private void handle(String command) {
        try {
            if ("help".equalsIgnoreCase(command)) {
                printHelp();
                return;
            }
            if ("list-restaurants".equalsIgnoreCase(command)) {
                listRestaurants();
                return;
            }
            if (command.startsWith("add-restaurant|")) {
                addRestaurant(command);
                return;
            }
            if (command.startsWith("delete-restaurant|")) {
                deleteRestaurant(command);
                return;
            }
            if (command.startsWith("list-foods|")) {
                listFoods(command);
                return;
            }
            if (command.startsWith("add-food|")) {
                addFood(command);
                return;
            }
            if (command.startsWith("delete-food|")) {
                deleteFood(command);
                return;
            }
            System.out.println("未知命令，输入 help 查看可用命令。");
        } catch (BusinessException ex) {
            System.out.println("操作失败：" + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("命令格式错误，输入 help 查看示例。原因：" + ex.getMessage());
        }
    }

    private void listRestaurants() {
        List<Restaurant> restaurants = adminCatalogService.listRestaurants();
        if (restaurants.isEmpty()) {
            System.out.println("暂无餐厅。");
            return;
        }
        restaurants.forEach(restaurant -> System.out.printf(
                "#%d %s | %s | 评分 %s | %s%n",
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getDescription(),
                restaurant.getRating(),
                restaurant.getDeliveryTime()
        ));
    }

    private void addRestaurant(String command) {
        String[] parts = split(command, 5);
        Restaurant restaurant = adminCatalogService.addRestaurant(
                parts[1],
                parts[2],
                new BigDecimal(parts[3]),
                parts[4]
        );
        System.out.printf("餐厅已创建：#%d %s%n", restaurant.getId(), restaurant.getName());
    }

    private void deleteRestaurant(String command) {
        String[] parts = split(command, 2);
        Long restaurantId = Long.parseLong(parts[1]);
        adminCatalogService.deleteRestaurant(restaurantId);
        System.out.printf("餐厅已删除：#%d%n", restaurantId);
    }

    private void listFoods(String command) {
        String[] parts = split(command, 2);
        Long restaurantId = Long.parseLong(parts[1]);
        List<Food> foods = adminCatalogService.listFoods(restaurantId);
        if (foods.isEmpty()) {
            System.out.println("该餐厅暂无菜品。");
            return;
        }
        foods.forEach(food -> System.out.printf(
                "#%d 餐厅#%d %s | %s | ￥%s | available=%s%n",
                food.getId(),
                food.getRestaurant().getId(),
                food.getName(),
                food.getDescription(),
                food.getPrice(),
                food.getAvailable()
        ));
    }

    private void addFood(String command) {
        String[] parts = split(command, 5);
        Long restaurantId = Long.parseLong(parts[1]);
        Food food = adminCatalogService.addFood(
                restaurantId,
                parts[2],
                parts[3],
                new BigDecimal(parts[4])
        );
        System.out.printf("菜品已创建：#%d %s%n", food.getId(), food.getName());
    }

    private void deleteFood(String command) {
        String[] parts = split(command, 2);
        Long foodId = Long.parseLong(parts[1]);
        adminCatalogService.deleteFood(foodId);
        System.out.printf("菜品已删除：#%d%n", foodId);
    }

    private String[] split(String command, int expectedLength) {
        String[] parts = command.split("\\|", -1);
        if (parts.length != expectedLength) {
            throw new IllegalArgumentException("字段数量不正确");
        }
        return parts;
    }

    private void printHelp() {
        System.out.println("""
                管理员控制台已启用。可用命令：
                  help
                  list-restaurants
                  add-restaurant|餐厅名|餐厅描述|评分0-5|配送时间
                  delete-restaurant|餐厅ID
                  list-foods|餐厅ID
                  add-food|餐厅ID|菜品名|菜品描述|价格
                  delete-food|菜品ID
                  exit

                示例：
                  add-restaurant|饭团新品店|简餐、饮品、小吃|4.7|35 分钟
                  add-food|1|招牌鸡腿饭|鸡腿鲜嫩，酱汁浓郁|26.80
                """);
    }
}
