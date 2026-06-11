package com.gluttonous.service;

import com.gluttonous.dto.CreateEventRequest;
import com.gluttonous.dto.EventFoodRequest;
import com.gluttonous.dto.EventPickupStopRequest;
import com.gluttonous.exception.BusinessException;
import com.gluttonous.model.Event;
import com.gluttonous.model.EventFood;
import com.gluttonous.model.EventPickupStop;
import com.gluttonous.model.EventStatus;
import com.gluttonous.model.Food;
import com.gluttonous.model.PickupAddress;
import com.gluttonous.repository.EventFoodRepository;
import com.gluttonous.repository.EventPickupStopRepository;
import com.gluttonous.repository.EventRepository;
import com.gluttonous.repository.FoodRepository;
import com.gluttonous.repository.PickupAddressRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.List.of;

@Service
public class EventService {
    private final EventRepository eventRepository;
    private final EventFoodRepository eventFoodRepository;
    private final EventPickupStopRepository eventPickupStopRepository;
    private final PickupAddressRepository pickupAddressRepository;
    private final FoodRepository foodRepository;

    public EventService(
            EventRepository eventRepository,
            EventFoodRepository eventFoodRepository,
            EventPickupStopRepository eventPickupStopRepository,
            PickupAddressRepository pickupAddressRepository,
            FoodRepository foodRepository
    ) {
        this.eventRepository = eventRepository;
        this.eventFoodRepository = eventFoodRepository;
        this.eventPickupStopRepository = eventPickupStopRepository;
        this.pickupAddressRepository = pickupAddressRepository;
        this.foodRepository = foodRepository;
    }

    @Transactional(readOnly = true)
    public Page<Event> listEvents(int page, int size) {
        int pageNumber = Math.max(0, page);
        int pageSize = Math.max(1, Math.min(size, 100));
        return eventRepository.findAllByOrderByEventDateDescIdDesc(PageRequest.of(pageNumber, pageSize));
    }

    @Transactional
    public Event createEvent(CreateEventRequest request) {
        validateText(request.name(), "Event 名称不能为空");
        Event event = new Event(request.name().trim(), request.eventDate(), trimToNull(request.description()));
        Event saved = eventRepository.save(event);
        updatePickupStops(saved.getId(), request.pickupStops() == null ? List.of() : request.pickupStops());
        return saved;
    }

    @Transactional(readOnly = true)
    public Event getEvent(Long eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "Event 不存在"));
    }

    @Transactional(readOnly = true)
    public Event getActiveEvent() {
        return eventRepository.findFirstByStatusOrderByEventDateDescIdDesc(EventStatus.ACTIVE)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "当前没有 active 的 Event"));
    }

    @Transactional(readOnly = true)
    public Event getVisibleEvent() {
        return eventRepository.findFirstByStatusInOrderByEventDateDescIdDesc(of(EventStatus.ACTIVE, EventStatus.INACTIVE))
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "当前没有可展示的 Event"));
    }

    @Transactional(readOnly = true)
    public Event resolveEvent(Long eventId) {
        return eventId == null ? getActiveEvent() : getEvent(eventId);
    }

    @Transactional(readOnly = true)
    public Event resolveVisibleEvent(Long eventId) {
        return eventId == null ? getVisibleEvent() : getEvent(eventId);
    }

    @Transactional(readOnly = true)
    public Event resolveUserVisibleEvent(Long eventId) {
        if (eventId == null) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请先选择 Event");
        }
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.ACTIVE && event.getStatus() != EventStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Event 不可展示");
        }
        return event;
    }

    @Transactional(readOnly = true)
    public List<EventFood> listEventFoods(Long eventId) {
        return eventFoodRepository.findByEventOrderByFoodRestaurantIdAscFoodIdAsc(getEvent(eventId));
    }

    @Transactional(readOnly = true)
    public List<EventFood> listEventFoodsByRestaurant(Event event, Long restaurantId) {
        return eventFoodRepository.findByEventAndFoodRestaurantIdOrderByFoodIdAsc(event, restaurantId);
    }

    @Transactional(readOnly = true)
    public List<EventPickupStop> listPickupStops(Long eventId) {
        return eventPickupStopRepository.findByEventOrderByStopNumberAsc(getEvent(eventId));
    }

    @Transactional(readOnly = true)
    public List<PickupAddress> listPickupAddresses(String query, int size) {
        int pageSize = Math.max(1, Math.min(size, 100));
        if (query == null || query.isBlank()) {
            return pickupAddressRepository.findAllByOrderByUpdatedAtDesc(PageRequest.of(0, pageSize));
        }
        return pickupAddressRepository.findByAddressContainingIgnoreCaseOrderByUpdatedAtDesc(query.trim(), PageRequest.of(0, pageSize));
    }

    @Transactional
    public List<EventPickupStop> updatePickupStops(Long eventId, List<EventPickupStopRequest> stops) {
        Event event = getEvent(eventId);
        if (event.getStatus() == EventStatus.CLOSED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Event 已关闭，不能修改取餐站点");
        }
        List<EventPickupStopRequest> normalized = stops == null ? List.of() : stops;
        validatePickupStops(normalized);
        eventPickupStopRepository.deleteByEvent(event);
        eventPickupStopRepository.flush();
        for (EventPickupStopRequest stop : normalized) {
            PickupAddress address = resolvePickupAddress(stop.pickupAddressId(), stop.pickupAddress(), stop.pickupAddressDescription());
            eventPickupStopRepository.save(new EventPickupStop(
                    event,
                    address,
                    stop.stopNumber(),
                    stop.estimatedArrivalTime(),
                    stop.estimatedStayMinutes()
            ));
        }
        return eventPickupStopRepository.findByEventOrderByStopNumberAsc(event);
    }

    @Transactional
    public List<EventFood> updateEventFoods(Long eventId, List<EventFoodRequest> items) {
        Event event = getEvent(eventId);
        if (event.getStatus() == EventStatus.CLOSED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Event 已关闭，不能修改菜品配置");
        }
        List<Long> foodIds = items.stream().map(EventFoodRequest::foodId).distinct().toList();
        if (foodIds.isEmpty()) {
            eventFoodRepository.deleteByEvent(event);
            return List.of();
        }

        Map<Long, Food> foodsById = foodRepository.findAllById(foodIds).stream()
                .collect(Collectors.toMap(Food::getId, Function.identity()));
        if (foodsById.size() != foodIds.size()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "部分菜品不存在");
        }

        eventFoodRepository.deleteByEventAndFoodIdNotIn(event, foodIds);
        for (EventFoodRequest item : items) {
            Food food = foodsById.get(item.foodId());
            EventFood eventFood = eventFoodRepository.findByEventAndFood(event, food)
                    .orElseGet(() -> new EventFood(event, food, item.quotaLimit()));
            eventFood.updateQuotaLimit(item.quotaLimit());
            eventFoodRepository.save(eventFood);
        }
        return eventFoodRepository.findByEventOrderByFoodRestaurantIdAscFoodIdAsc(event);
    }

    @Transactional
    public Event activate(Long eventId) {
        Event event = getEvent(eventId);
        if (event.getStatus() == EventStatus.CLOSED) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Event 已关闭，不能 active");
        }
        if (eventRepository.existsByStatus(EventStatus.ACTIVE) && event.getStatus() != EventStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "已有 active Event，请先 deactive 或 close 当前 Event");
        }
        if (eventFoodRepository.findByEventOrderByFoodRestaurantIdAscFoodIdAsc(event).isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请先为 Event 选择商铺和菜品");
        }
        if (eventPickupStopRepository.findByEventOrderByStopNumberAsc(event).isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "请先为 Event 配置取餐站点");
        }
        event.activate();
        return eventRepository.save(event);
    }

    @Transactional
    public Event deactivate(Long eventId) {
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.ACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "只有 ACTIVE Event 可以 deactive");
        }
        event.deactivate();
        return eventRepository.save(event);
    }

    @Transactional
    public Event reactivate(Long eventId) {
        Event event = getEvent(eventId);
        if (event.getStatus() != EventStatus.INACTIVE) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "只有 INACTIVE Event 可以 reactive");
        }
        if (eventRepository.existsByStatus(EventStatus.ACTIVE)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "已有 active Event，请先 deactive 或 close 当前 Event");
        }
        event.reactivate();
        return eventRepository.save(event);
    }

    @Transactional
    public Event close(Long eventId) {
        Event event = getEvent(eventId);
        if (event.getStatus() == EventStatus.CLOSED) {
            return event;
        }
        event.close();
        return eventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public EventFood requireEventFood(Event event, Food food) {
        return eventFoodRepository.findByEventAndFood(event, food)
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST, "菜品不在当前 Event 中"));
    }

    private void validateText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private PickupAddress resolvePickupAddress(Long pickupAddressId, String pickupAddress, String pickupAddressDescription) {
        if (pickupAddressId != null) {
            PickupAddress address = pickupAddressRepository.findById(pickupAddressId)
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "取餐地址不存在"));
            address.touch(pickupAddressDescription);
            return pickupAddressRepository.save(address);
        }
        validateText(pickupAddress, "取餐地址不能为空");
        String normalized = pickupAddress.trim();
        return pickupAddressRepository.findByAddressIgnoreCase(normalized)
                .map(address -> {
                    address.touch(pickupAddressDescription);
                    return pickupAddressRepository.save(address);
                })
                .orElseGet(() -> pickupAddressRepository.save(new PickupAddress(normalized, trimToNull(pickupAddressDescription))));
    }

    private void validatePickupStops(List<EventPickupStopRequest> stops) {
        HashSet<Integer> stopNumbers = new HashSet<>();
        for (EventPickupStopRequest stop : stops) {
            if (stop.stopNumber() == null || stop.stopNumber() < 1) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "第几站必须大于 0");
            }
            if (!stopNumbers.add(stop.stopNumber())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "取餐站点序号不能重复");
            }
            if (stop.estimatedArrivalTime() == null) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "预估到达时间不能为空");
            }
            if (stop.estimatedStayMinutes() == null || stop.estimatedStayMinutes() < 1) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "预计停留时间必须大于 0");
            }
            if (stop.pickupAddressId() == null && (stop.pickupAddress() == null || stop.pickupAddress().isBlank())) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "请选择历史取餐地址或填写新地址");
            }
        }
    }
}
