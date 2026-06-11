package com.gluttonous.controller;

import com.gluttonous.dto.EventPickupStopResponse;
import com.gluttonous.dto.EventResponse;
import com.gluttonous.model.Event;
import com.gluttonous.service.EventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/active")
    public EventResponse activeEvent() {
        Event event = eventService.getActiveEvent();
        return EventResponse.from(
                event,
                eventService.listPickupStops(event.getId()).stream().map(EventPickupStopResponse::from).toList()
        );
    }

    @GetMapping("/current")
    public EventResponse currentEvent() {
        Event event = eventService.getVisibleEvent();
        return EventResponse.from(
                event,
                eventService.listPickupStops(event.getId()).stream().map(EventPickupStopResponse::from).toList()
        );
    }
}
