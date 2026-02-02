package com.factory.backend_assignment.service;

import com.factory.backend_assignment.dto.BatchSummary;
import com.factory.backend_assignment.dto.StatsResponse;
import com.factory.backend_assignment.model.MachineEvent;
import com.factory.backend_assignment.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository repository;

    public EventService(EventRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public BatchSummary processBatch(List<MachineEvent> events) {
        int accepted = 0;
        int deduped = 0;
        int updated = 0;
        int rejected = 0;
        List<BatchSummary.RejectionDetail> rejections = new ArrayList<>();

        Instant now = Instant.now();

        for (MachineEvent event : events) {
            // 1. Validation Logic
            if (event.getDurationMs() < 0 || event.getDurationMs() > Duration.ofHours(6).toMillis()) {
                rejected++;
                rejections.add(new BatchSummary.RejectionDetail(event.getEventId(), "INVALID_DURATION"));
                continue;
            }

            if (event.getEventTime().isAfter(now.plus(Duration.ofMinutes(15)))) {
                rejected++;
                rejections.add(new BatchSummary.RejectionDetail(event.getEventId(), "EVENT_IN_FUTURE"));
                continue;
            }

            // Set received time
            event.setReceivedTime(now);

            // 2. Dedupe / Update Logic
            Optional<MachineEvent> existingOpt = repository.findById(event.getEventId());

            if (existingOpt.isPresent()) {
                MachineEvent existing = existingOpt.get();
                if (existing.hasSamePayload(event)) {
                    deduped++; 
                } else {
                    repository.save(event); 
                    updated++;
                }
            } else {
                repository.save(event);
                accepted++;
            }
        }

        // Using Constructor instead of Builder
        return new BatchSummary(accepted, deduped, updated, rejected, rejections);
    }
    
    // Stats Logic
    public StatsResponse getStats(String machineId, Instant start, Instant end) {
        List<MachineEvent> events = repository.findByMachineIdAndEventTimeBetween(machineId, start, end);
        
        long validEventsCount = events.size();
        long defectsCount = events.stream()
                .filter(e -> e.getDefectCount() != -1) // Ignore -1
                .mapToInt(MachineEvent::getDefectCount)
                .sum();
        
        double windowHours = Duration.between(start, end).toSeconds() / 3600.0;
        if(windowHours == 0) windowHours = 1; 

        double avgDefectRate = (validEventsCount == 0) ? 0.0 : defectsCount / windowHours;
        String status = avgDefectRate < 2.0 ? "Healthy" : "Warning";

        return new StatsResponse(machineId, start, end, validEventsCount, defectsCount, avgDefectRate, status);
    }
}