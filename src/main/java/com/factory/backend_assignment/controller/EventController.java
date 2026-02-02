package com.factory.backend_assignment.controller;

import com.factory.backend_assignment.dto.BatchSummary;
import com.factory.backend_assignment.model.MachineEvent;
import com.factory.backend_assignment.service.EventService;
import com.factory.backend_assignment.dto.StatsResponse;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @PostMapping("/events/batch")
    public BatchSummary ingestBatch(@RequestBody List<MachineEvent> events) {
        return service.processBatch(events);
    }

    @GetMapping("/stats")
    public StatsResponse getStats(@RequestParam String machineId, 
                                  @RequestParam String start, 
                                  @RequestParam String end) {
        return service.getStats(machineId, Instant.parse(start), Instant.parse(end));
    }
}