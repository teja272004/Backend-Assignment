package com.factory.backend_assignment.repository;

import com.factory.backend_assignment.model.MachineEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<MachineEvent, String> {
    
    // Custom query to find events in a time window for a specific machine
    List<MachineEvent> findByMachineIdAndEventTimeBetween(String machineId, Instant start, Instant end);
    
    // For Top Defect Lines (Assuming MachineId = LineId for this assignment)
    List<MachineEvent> findByEventTimeBetween(Instant from, Instant to);
}