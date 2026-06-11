package com.gluttonous.controller;

import com.gluttonous.dto.CreateEventRequest;
import com.gluttonous.dto.EventFoodResponse;
import com.gluttonous.dto.EventPickupStopResponse;
import com.gluttonous.dto.EventResponse;
import com.gluttonous.dto.PageResponse;
import com.gluttonous.dto.PickupAddressResponse;
import com.gluttonous.dto.UpdateEventFoodsRequest;
import com.gluttonous.dto.UpdateEventPickupStopsRequest;
import com.gluttonous.service.AuthService;
import com.gluttonous.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/events")
public class AdminEventController {
    private final AuthService authService;
    private final EventService eventService;

    public AdminEventController(AuthService authService, EventService eventService) {
        this.authService = authService;
        this.eventService = eventService;
    }

    @GetMapping
    public PageResponse<EventResponse> listEvents(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size
    ) {
        requireAdmin(authorization);
        return PageResponse.from(eventService.listEvents(page, size).map(event -> EventResponse.from(
                event,
                eventService.listPickupStops(event.getId()).stream().map(EventPickupStopResponse::from).toList()
        )));
    }

    @GetMapping("/pickup-addresses")
    public List<PickupAddressResponse> listPickupAddresses(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "size", defaultValue = "50") int size
    ) {
        requireAdmin(authorization);
        return eventService.listPickupAddresses(query, size).stream().map(PickupAddressResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse createEvent(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CreateEventRequest request
    ) {
        requireAdmin(authorization);
        var event = eventService.createEvent(request);
        return EventResponse.from(
                event,
                eventService.listPickupStops(event.getId()).stream().map(EventPickupStopResponse::from).toList()
        );
    }

    @GetMapping("/{eventId}")
    public EventResponse getEvent(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return EventResponse.from(
                eventService.getEvent(eventId),
                eventService.listPickupStops(eventId).stream().map(EventPickupStopResponse::from).toList()
        );
    }

    @GetMapping("/{eventId}/foods")
    public List<EventFoodResponse> listEventFoods(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return eventService.listEventFoods(eventId).stream().map(EventFoodResponse::from).toList();
    }

    @GetMapping("/{eventId}/pickup-stops")
    public List<EventPickupStopResponse> listPickupStops(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return eventService.listPickupStops(eventId).stream().map(EventPickupStopResponse::from).toList();
    }

    @PutMapping("/{eventId}/pickup-stops")
    public List<EventPickupStopResponse> updatePickupStops(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId,
            @Valid @RequestBody UpdateEventPickupStopsRequest request
    ) {
        requireAdmin(authorization);
        return eventService.updatePickupStops(eventId, request.stops()).stream().map(EventPickupStopResponse::from).toList();
    }

    @PutMapping("/{eventId}/foods")
    public List<EventFoodResponse> updateEventFoods(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId,
            @Valid @RequestBody UpdateEventFoodsRequest request
    ) {
        requireAdmin(authorization);
        return eventService.updateEventFoods(eventId, request.items()).stream().map(EventFoodResponse::from).toList();
    }

    @PostMapping("/{eventId}/activate")
    public EventResponse activate(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return EventResponse.from(eventService.activate(eventId));
    }

    @PostMapping("/{eventId}/deactivate")
    public EventResponse deactivate(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return EventResponse.from(eventService.deactivate(eventId));
    }

    @PostMapping("/{eventId}/reactivate")
    public EventResponse reactivate(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return EventResponse.from(eventService.reactivate(eventId));
    }

    @PostMapping("/{eventId}/close")
    public EventResponse close(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long eventId
    ) {
        requireAdmin(authorization);
        return EventResponse.from(eventService.close(eventId));
    }

    private void requireAdmin(String authorization) {
        authService.requireAdmin(authorization);
    }
}
