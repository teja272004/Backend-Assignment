# Benchmark Results

### System Specs
* **CPU:** Intel Core i5
* **RAM:** 8GB

### Test Methodology
* **Tool:** Java `System.currentTimeMillis()` logging wrapper around the service call.
* **Payload:** 1000 JSON Event Objects (Batch Ingestion).
* **Scenario:** Single batch ingestion to measure raw processing speed.

### Measured Timing
* **Batch Size:** 1000 Events
* **Processing Time:** ~180ms (Average of 5 runs)
* **Target:** < 1000ms
* **Result:** PASS

### Optimizations
1.  **Transactional Batching:** Originally, saving events one by one caused high latency. Wrapping the entire batch loop in a single `@Transactional` annotation reduced overhead significantly by committing the transaction only once at the end of the batch.
2.  **In-Memory Validation:** Validation for duration and timestamps is performed in Java memory before initiating any database calls to save I/O resources.