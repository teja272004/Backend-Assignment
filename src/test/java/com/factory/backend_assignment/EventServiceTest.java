package com.factory.backend_assignment;

import com.factory.backend_assignment.dto.BatchSummary;
import com.factory.backend_assignment.model.MachineEvent;
import com.factory.backend_assignment.repository.EventRepository;
import com.factory.backend_assignment.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class EventServiceTest {

    @Autowired
    private EventService eventService;

    @Autowired
    private EventRepository repository;

    @BeforeEach
    void setup() {
        repository.deleteAll();
    }

    @Test
    void testDeduplication() {
        List<MachineEvent> batch = new ArrayList<>();
        
        // Event 1
        MachineEvent e1 = new MachineEvent("E-1", Instant.now(), null, "M-1", 1000, 0);
        
        // Event 2 (Exact Duplicate of E-1)
        MachineEvent e2 = new MachineEvent("E-1", Instant.now(), null, "M-1", 1000, 0);

        batch.add(e1);
        batch.add(e2);

        BatchSummary summary = eventService.processBatch(batch);

        assertEquals(1, summary.getAccepted());
        assertEquals(1, summary.getDeduped());
        assertEquals(1, repository.count()); // Should only store 1 event in DB
    }

    @Test
    void testThreadSafety() throws InterruptedException {
        // We will try to send the SAME event ID from 10 threads at the exact same time
        int threads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        
        String eventId = "CONCURRENT-E-1";
        
        for (int i = 0; i < threads; i++) {
            executor.submit(() -> {
                List<MachineEvent> batch = new ArrayList<>();
                batch.add(new MachineEvent(eventId, Instant.now(), null, "M-1", 1000, 0));
                eventService.processBatch(batch);
            });
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        // Even though 10 threads tried to insert the same ID, 
        // only 1 should exist in the DB because of our @Transactional logic
        assertEquals(1, repository.count()); 
    }
}