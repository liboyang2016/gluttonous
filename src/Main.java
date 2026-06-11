import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 一个零依赖的外卖订餐 Java 后端 Demo。
 *
 * <p>启动后监听 8080 端口，提供微信小程序登录、普通账号登录、餐厅、菜单、购物车和下单接口。
 * 为了方便初学者直接运行，这里使用 JDK 自带的 HttpServer 和内存数据存储。</p>
 */
public class Main {
    private static final int PORT = 8080;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final AtomicLong USER_ID = new AtomicLong(1);
    private static final AtomicLong ORDER_ID = new AtomicLong(1);

    private static final Map<String, User> usersByUsername = new ConcurrentHashMap<>();
    private static final Map<String, Long> userIdByWxOpenId = new ConcurrentHashMap<>();
    private static final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();
    private static final Map<Long, User> usersById = new ConcurrentHashMap<>();
    private static final Map<Long, String> wxSessionKeyByUserId = new ConcurrentHashMap<>();
    private static final Map<Long, Restaurant> restaurants = new LinkedHashMap<>();
    private static final Map<Long, Food> foods = new LinkedHashMap<>();
    private static final Map<Long, Map<Long, Integer>> cartsByUserId = new ConcurrentHashMap<>();
    private static final Map<Long, List<Order>> ordersByUserId = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        seedData();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api", Main::handleApi);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("外卖订餐后端已启动：http://localhost:" + PORT);
        System.out.println("健康检查：GET http://localhost:" + PORT + "/api/health");
    }

    private static void handleApi(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange.getResponseHeaders());
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        try {
            String method = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
            String path = normalizePath(exchange.getRequestURI().getPath());

            if ("GET".equals(method) && "/api/health".equals(path)) {
                sendJson(exchange, 200, jsonObject("status", "ok", "message", "外卖订餐系统运行中"));
                return;
            }
            if ("POST".equals(method) && "/api/auth/register".equals(path)) {
                register(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/auth/login".equals(path)) {
                login(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/wx/login".equals(path)) {
                wxLogin(exchange);
                return;
            }
            if ("GET".equals(method) && "/api/me".equals(path)) {
                getCurrentUser(exchange, requireLogin(exchange));
                return;
            }
            if ("GET".equals(method) && "/api/restaurants".equals(path)) {
                listRestaurants(exchange);
                return;
            }
            if ("GET".equals(method) && path.matches("/api/restaurants/\\d+/foods")) {
                listFoods(exchange, Long.parseLong(path.split("/")[3]));
                return;
            }
            if ("GET".equals(method) && "/api/cart".equals(path)) {
                getCart(exchange, requireLogin(exchange));
                return;
            }
            if ("POST".equals(method) && "/api/cart/items".equals(path)) {
                addCartItem(exchange, requireLogin(exchange));
                return;
            }
            if ("DELETE".equals(method) && path.matches("/api/cart/items/\\d+")) {
                removeCartItem(exchange, requireLogin(exchange), Long.parseLong(path.split("/")[4]));
                return;
            }
            if ("POST".equals(method) && "/api/orders".equals(path)) {
                createOrder(exchange, requireLogin(exchange));
                return;
            }
            if ("GET".equals(method) && "/api/orders".equals(path)) {
                listOrders(exchange, requireLogin(exchange));
                return;
            }

            sendError(exchange, 404, "接口不存在");
        } catch (BusinessException e) {
            sendError(exchange, e.statusCode, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            sendError(exchange, 500, "服务器内部错误：" + e.getMessage());
        }
    }

    private static void register(HttpExchange exchange) throws IOException {
        Map<String, String> body = parseJsonBody(exchange);
        String username = requireText(body, "username", "用户名不能为空");
        String password = requireText(body, "password", "密码不能为空");
        String phone = body.getOrDefault("phone", "").trim();

        if (usersByUsername.containsKey(username)) {
            throw new BusinessException(409, "用户名已存在");
        }

        User user = new User(USER_ID.getAndIncrement(), username, password, phone, "PASSWORD", "", "");
        usersByUsername.put(username, user);
        usersById.put(user.id, user);
        String token = createToken(user.id);

        sendJson(exchange, 201, jsonObject(
                "message", "注册成功",
                "token", token,
                "user", userToJson(user)
        ));
    }

    private static void login(HttpExchange exchange) throws IOException {
        Map<String, String> body = parseJsonBody(exchange);
        String username = requireText(body, "username", "用户名不能为空");
        String password = requireText(body, "password", "密码不能为空");

        User user = usersByUsername.get(username);
        if (user == null || !Objects.equals(user.password, password)) {
            throw new BusinessException(401, "用户名或密码错误");
        }

        sendJson(exchange, 200, jsonObject(
                "message", "登录成功",
                "token", createToken(user.id),
                "user", userToJson(user)
        ));
    }

    private static void wxLogin(HttpExchange exchange) throws IOException, InterruptedException {
        Map<String, String> body = parseJsonBody(exchange);
        String code = requireText(body, "code", "微信登录 code 不能为空");

        WeChatSession session = exchangeCodeForWeChatSession(code);
        User user = findOrCreateWeChatUser(session);
        String token = createToken(user.id);

        sendJson(exchange, 200, jsonObject(
                "message", "微信登录成功",
                "token", token,
                "user", userToJson(user)
        ));
    }

    private static void getCurrentUser(HttpExchange exchange, User user) throws IOException {
        sendJson(exchange, 200, jsonObject("user", userToJson(user)));
    }

    private static WeChatSession exchangeCodeForWeChatSession(String code) throws IOException, InterruptedException {
        String appId = System.getenv("WX_APP_ID");
        String appSecret = System.getenv("WX_APP_SECRET");

        if (isBlank(appId) || isBlank(appSecret)) {
            // 本地开发时通常还没有真实小程序 appid/secret。这里提供 mock，方便先把小程序端流程跑通。
            // 生产环境必须配置 WX_APP_ID 和 WX_APP_SECRET，并由服务端调用微信 code2Session。
            return new WeChatSession("mock_openid_" + code, "mock_session_key_" + code, "");
        }

        String url = "https://api.weixin.qq.com/sns/jscode2session"
                + "?appid=" + encode(appId)
                + "&secret=" + encode(appSecret)
                + "&js_code=" + encode(code)
                + "&grant_type=authorization_code";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();
        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() != 200) {
            throw new BusinessException(502, "调用微信 code2Session 失败，HTTP 状态码：" + response.statusCode());
        }

        Map<String, String> result = parseFlatJson(response.body());
        String errCode = result.getOrDefault("errcode", "0");
        if (!"0".equals(errCode)) {
            throw new BusinessException(401, "微信登录失败：" + result.getOrDefault("errmsg", "errcode=" + errCode));
        }

        String openId = result.get("openid");
        String sessionKey = result.get("session_key");
        if (isBlank(openId) || isBlank(sessionKey)) {
            throw new BusinessException(502, "微信 code2Session 响应缺少 openid 或 session_key");
        }
        return new WeChatSession(openId, sessionKey, result.getOrDefault("unionid", ""));
    }

    private static User findOrCreateWeChatUser(WeChatSession session) {
        Long userId = userIdByWxOpenId.get(session.openId);
        if (userId != null) {
            wxSessionKeyByUserId.put(userId, session.sessionKey);
            return usersById.get(userId);
        }

        long newUserId = USER_ID.getAndIncrement();
        String username = "wx_" + newUserId;
        User user = new User(newUserId, username, "", "", "WECHAT", session.openId, session.unionId);
        usersById.put(user.id, user);
        usersByUsername.put(username, user);
        userIdByWxOpenId.put(session.openId, user.id);
        wxSessionKeyByUserId.put(user.id, session.sessionKey);
        return user;
    }

    private static void listRestaurants(HttpExchange exchange) throws IOException {
        List<String> result = new ArrayList<>();
        for (Restaurant restaurant : restaurants.values()) {
            result.add(restaurantToJson(restaurant));
        }
        sendJson(exchange, 200, jsonObject("data", jsonArray(result)));
    }

    private static void listFoods(HttpExchange exchange, long restaurantId) throws IOException {
        if (!restaurants.containsKey(restaurantId)) {
            throw new BusinessException(404, "餐厅不存在");
        }

        List<String> result = new ArrayList<>();
        for (Food food : foods.values()) {
            if (food.restaurantId == restaurantId) {
                result.add(foodToJson(food));
            }
        }
        sendJson(exchange, 200, jsonObject("data", jsonArray(result)));
    }

    private static void addCartItem(HttpExchange exchange, User user) throws IOException {
        Map<String, String> body = parseJsonBody(exchange);
        long foodId = requireLong(body, "foodId", "菜品 ID 不能为空");
        int quantity = (int) requireLong(body, "quantity", "数量不能为空");

        if (quantity <= 0) {
            throw new BusinessException(400, "数量必须大于 0");
        }
        if (!foods.containsKey(foodId)) {
            throw new BusinessException(404, "菜品不存在");
        }

        Map<Long, Integer> cart = cartsByUserId.computeIfAbsent(user.id, ignored -> new ConcurrentHashMap<>());
        cart.merge(foodId, quantity, Integer::sum);
        getCart(exchange, user);
    }

    private static void getCart(HttpExchange exchange, User user) throws IOException {
        Map<Long, Integer> cart = cartsByUserId.getOrDefault(user.id, Map.of());
        sendJson(exchange, 200, cartToJson(cart));
    }

    private static void removeCartItem(HttpExchange exchange, User user, long foodId) throws IOException {
        Map<Long, Integer> cart = cartsByUserId.get(user.id);
        if (cart != null) {
            cart.remove(foodId);
        }
        sendJson(exchange, 200, jsonObject("message", "已从购物车移除"));
    }

    private static void createOrder(HttpExchange exchange, User user) throws IOException {
        Map<String, String> body = parseJsonBody(exchange);
        Map<Long, Integer> cart = cartsByUserId.getOrDefault(user.id, Map.of());
        if (cart.isEmpty()) {
            throw new BusinessException(400, "购物车为空，无法下单");
        }

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Food food = foods.get(entry.getKey());
            if (food == null) {
                continue;
            }
            OrderItem item = new OrderItem(food.id, food.name, food.price, entry.getValue());
            items.add(item);
            totalAmount = totalAmount.add(food.price.multiply(BigDecimal.valueOf(entry.getValue())));
        }

        Order order = new Order(
                ORDER_ID.getAndIncrement(),
                user.id,
                items,
                totalAmount,
                "CREATED",
                body.getOrDefault("receiverName", "").trim(),
                body.getOrDefault("receiverPhone", "").trim(),
                body.getOrDefault("deliveryAddress", "").trim(),
                body.getOrDefault("remark", "").trim(),
                LocalDateTime.now().format(TIME_FORMATTER)
        );
        ordersByUserId.computeIfAbsent(user.id, ignored -> new ArrayList<>()).add(order);
        cartsByUserId.remove(user.id);

        sendJson(exchange, 201, jsonObject("message", "下单成功", "order", orderToJson(order)));
    }

    private static void listOrders(HttpExchange exchange, User user) throws IOException {
        List<String> result = new ArrayList<>();
        for (Order order : ordersByUserId.getOrDefault(user.id, List.of())) {
            result.add(orderToJson(order));
        }
        sendJson(exchange, 200, jsonObject("data", jsonArray(result)));
    }

    private static User requireLogin(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "请先登录，并在 Authorization 头中传入 Bearer token");
        }

        Long userId = tokenToUserId.get(authorization.substring("Bearer ".length()).trim());
        User user = userId == null ? null : usersById.get(userId);
        if (user == null) {
            throw new BusinessException(401, "登录状态无效，请重新登录");
        }
        return user;
    }

    private static Map<String, String> parseJsonBody(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
        Map<String, String> result = new HashMap<>();
        if (body.isEmpty()) {
            return result;
        }
        if (!body.startsWith("{") || !body.endsWith("}")) {
            throw new BusinessException(400, "请求体必须是 JSON 对象");
        }

        String content = body.substring(1, body.length() - 1).trim();
        if (content.isEmpty()) {
            return result;
        }

        for (String pair : splitTopLevel(content)) {
            int colonIndex = findTopLevelColon(pair);
            if (colonIndex <= 0) {
                throw new BusinessException(400, "JSON 格式错误");
            }
            String key = unquote(pair.substring(0, colonIndex).trim());
            String value = unquote(pair.substring(colonIndex + 1).trim());
            result.put(key, value);
        }
        return result;
    }

    private static Map<String, String> parseFlatJson(String json) {
        String body = json == null ? "" : json.trim();
        Map<String, String> result = new HashMap<>();
        if (body.isEmpty()) {
            return result;
        }
        if (!body.startsWith("{") || !body.endsWith("}")) {
            throw new BusinessException(502, "第三方接口返回的 JSON 格式错误");
        }

        String content = body.substring(1, body.length() - 1).trim();
        if (content.isEmpty()) {
            return result;
        }

        for (String pair : splitTopLevel(content)) {
            int colonIndex = findTopLevelColon(pair);
            if (colonIndex <= 0) {
                throw new BusinessException(502, "第三方接口返回的 JSON 字段格式错误");
            }
            String key = unquote(pair.substring(0, colonIndex).trim());
            String value = unquote(pair.substring(colonIndex + 1).trim());
            result.put(key, value);
        }
        return result;
    }

    private static int findTopLevelColon(String pair) {
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < pair.length(); i++) {
            char c = pair.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (c == ':' && !inString) {
                return i;
            }
        }
        return -1;
    }

    private static List<String> splitTopLevel(String content) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\') {
                current.append(c);
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
            }
            if (c == ',' && !inString) {
                result.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString().trim());
        return result;
    }

    private static String requireText(Map<String, String> body, String key, String errorMessage) {
        String value = body.getOrDefault(key, "").trim();
        if (value.isEmpty()) {
            throw new BusinessException(400, errorMessage);
        }
        return value;
    }

    private static long requireLong(Map<String, String> body, String key, String errorMessage) {
        String value = requireText(body, key, errorMessage);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new BusinessException(400, key + " 必须是数字");
        }
    }

    private static String createToken(long userId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenToUserId.put(token, userId);
        return token;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static void seedData() {
        addRestaurant(1, "饭团优选", "家常菜、盖饭、炒菜", 4.8, "30 分钟");
        addRestaurant(2, "暖心粥铺", "粥、包子、小吃", 4.7, "25 分钟");
        addRestaurant(3, "深夜烧烤", "烧烤、炸串、饮料", 4.6, "40 分钟");

        addFood(1, 1, "黄焖鸡米饭", "鸡肉鲜嫩，汤汁浓郁", "23.80");
        addFood(2, 1, "番茄牛腩饭", "酸甜番茄配软烂牛腩", "29.90");
        addFood(3, 1, "鱼香肉丝盖饭", "经典川味下饭菜", "21.50");
        addFood(4, 2, "皮蛋瘦肉粥", "暖胃清淡，营养均衡", "15.00");
        addFood(5, 2, "鲜肉小笼包", "一笼 8 个，汤汁饱满", "18.00");
        addFood(6, 3, "羊肉串", "一份 5 串", "22.00");
        addFood(7, 3, "烤鸡翅", "一份 4 个", "26.00");
    }

    private static void addRestaurant(long id, String name, String description, double rating, String deliveryTime) {
        restaurants.put(id, new Restaurant(id, name, description, rating, deliveryTime));
    }

    private static void addFood(long id, long restaurantId, String name, String description, String price) {
        foods.put(id, new Food(id, restaurantId, name, description, new BigDecimal(price)));
    }

    private static String cartToJson(Map<Long, Integer> cart) {
        List<String> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            Food food = foods.get(entry.getKey());
            if (food == null) {
                continue;
            }
            int quantity = entry.getValue();
            BigDecimal subtotal = food.price.multiply(BigDecimal.valueOf(quantity));
            totalAmount = totalAmount.add(subtotal);
            items.add(jsonObject(
                    "foodId", food.id,
                    "name", food.name,
                    "price", money(food.price),
                    "quantity", quantity,
                    "subtotal", money(subtotal)
            ));
        }
        return jsonObject("items", jsonArray(items), "totalAmount", money(totalAmount));
    }

    private static String userToJson(User user) {
        return jsonObject(
                "id", user.id,
                "username", user.username,
                "phone", user.phone,
                "loginProvider", user.loginProvider,
                "wechatBound", !isBlank(user.wxOpenId)
        );
    }

    private static String restaurantToJson(Restaurant restaurant) {
        return jsonObject(
                "id", restaurant.id,
                "name", restaurant.name,
                "description", restaurant.description,
                "rating", restaurant.rating,
                "deliveryTime", restaurant.deliveryTime
        );
    }

    private static String foodToJson(Food food) {
        return jsonObject(
                "id", food.id,
                "restaurantId", food.restaurantId,
                "name", food.name,
                "description", food.description,
                "price", money(food.price)
        );
    }

    private static String orderToJson(Order order) {
        List<String> items = new ArrayList<>();
        for (OrderItem item : order.items) {
            items.add(jsonObject(
                    "foodId", item.foodId,
                    "name", item.foodName,
                    "price", money(item.price),
                    "quantity", item.quantity,
                    "subtotal", money(item.price.multiply(BigDecimal.valueOf(item.quantity)))
            ));
        }
        return jsonObject(
                "id", order.id,
                "userId", order.userId,
                "items", jsonArray(items),
                "totalAmount", money(order.totalAmount),
                "status", order.status,
                "receiverName", order.receiverName,
                "receiverPhone", order.receiverPhone,
                "deliveryAddress", order.deliveryAddress,
                "remark", order.remark,
                "createdAt", order.createdAt
        );
    }

    private static String jsonObject(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("keyValues 必须成对出现");
        }
        StringBuilder builder = new StringBuilder("{");
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(quote(String.valueOf(keyValues[i]))).append(':').append(jsonValue(keyValues[i + 1]));
        }
        return builder.append('}').toString();
    }

    private static String jsonArray(Collection<String> objects) {
        return "[" + String.join(",", objects) + "]";
    }

    private static String jsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        String text = String.valueOf(value);
        if ((text.startsWith("{") && text.endsWith("}")) || (text.startsWith("[") && text.endsWith("]"))) {
            return text;
        }
        return quote(text);
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }

    private static String unquote(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2) {
            return trimmed.substring(1, trimmed.length() - 1)
                    .replace("\\\"", "\"")
                    .replace("\\n", "\n")
                    .replace("\\\\", "\\");
        }
        return trimmed;
    }

    private static String money(BigDecimal value) {
        return value.setScale(2).toPlainString();
    }

    private static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        sendJson(exchange, statusCode, jsonObject("error", message));
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] response = json.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, response.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response);
        }
    }

    private static void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET,POST,DELETE,OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type,Authorization");
    }

    private static String normalizePath(String path) {
        if (path.length() > 1 && path.endsWith("/")) {
            return path.substring(0, path.length() - 1);
        }
        return path;
    }

    private record User(long id, String username, String password, String phone, String loginProvider, String wxOpenId,
                        String unionId) {
    }

    private record Restaurant(long id, String name, String description, double rating, String deliveryTime) {
    }

    private record Food(long id, long restaurantId, String name, String description, BigDecimal price) {
    }

    private record OrderItem(long foodId, String foodName, BigDecimal price, int quantity) {
    }

    private record Order(long id, long userId, List<OrderItem> items, BigDecimal totalAmount, String status,
                         String receiverName, String receiverPhone, String deliveryAddress, String remark,
                         String createdAt) {
    }

    private record WeChatSession(String openId, String sessionKey, String unionId) {
    }

    private static class BusinessException extends RuntimeException {
        private final int statusCode;

        private BusinessException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }
}
