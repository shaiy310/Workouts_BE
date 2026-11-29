package com.YaakoviCorp.Fit1337.controller;

import com.YaakoviCorp.Fit1337.model.ActivityEvent;
import com.YaakoviCorp.Fit1337.model.PagedActivityEventsResponse;
import com.YaakoviCorp.Fit1337.model.WeightChangeSummaryEntry;
import com.YaakoviCorp.Fit1337.security.model.AuthenticatedUser;
import com.YaakoviCorp.Fit1337.service.ActivityEventService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Validated
@RestController
@RequestMapping("/api/events")
public class ActivityEventController {
    private static final Logger log = LoggerFactory.getLogger(ActivityEventController.class);

    private final ActivityEventService eventService;

    public ActivityEventController(ActivityEventService eventService) {
        this.eventService = eventService;
    }

    // GET /api/events
    // GET /api/events?start=2026-11-01&end=2026-11-20&exerciseName=Bench%20Press&eventType=weight&page=0&size=20
    @GetMapping
    public ResponseEntity<PagedActivityEventsResponse> getEvents(
            @RequestParam(required = false) LocalDate start,
            @RequestParam(required = false) LocalDate end,
            @RequestParam(required = false) String exerciseName,
            @RequestParam(required = false) String eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        PagedActivityEventsResponse response = eventService.getUserEventsPaged(
                currentUser.id(), start, end, exerciseName, eventType, page, size
        );
        log.debug("controller=activity_events_read outcome=success userId={} page={} size={} totalCount={}",
                currentUser.id(), response.page(), response.size(), response.totalCount());
        return ResponseEntity.ok(response);
    }

    // GET /api/events/weights/summary
    // GET /api/events/weights/summary?exerciseName=Squat
    @GetMapping("/weights/summary")
    public ResponseEntity<?> getWeightChangeSummary(
            @RequestParam(required = false) String exerciseName,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        Map<String, WeightChangeSummaryEntry> summary =
                eventService.getWeightChangeSummary(currentUser.id(), exerciseName);
        log.debug("controller=weight_change_summary outcome=success userId={} exerciseName={} entries={}",
                currentUser.id(), exerciseName, summary.size());
        return ResponseEntity.ok(summary);
    }

    // POST /api/events
    @PostMapping
    public ResponseEntity<ActivityEvent> createEvent(
            @RequestBody @Valid ActivityEvent event,
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        var recorded = eventService.recordEvent(event, currentUser.id());
        if (recorded.isPresent()) {
            log.info("controller=activity_event_create outcome=success userId={} eventType={}",
                    currentUser.id(), event.getClass().getSimpleName());
            return ResponseEntity.status(HttpStatus.CREATED).body(recorded.get());
        }

        log.info("controller=activity_event_create outcome=success status=no_content userId={} eventType={}",
                currentUser.id(), event.getClass().getSimpleName());
        return ResponseEntity.noContent().build();
    }
}