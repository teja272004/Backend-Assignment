# Factory Backend Assignment

## 1. Architecture
This project is a Spring Boot application designed to ingest high-volume machine sensor data.
* **Language:** Java 21
* **Framework:** Spring Boot 3.x (Web, Data JPA)
* **Database:** H2 (In-memory, mimicking a production SQL DB)
* **Build Tool:** Maven

## 2. Approach & Logic
### Deduplication Strategy
We handle duplicates at the Service layer before database insertion:
1.  Check if `eventId` exists in the database.
2.  **If exists:** Compare the payload (Machine ID, Duration, Defect Count, Event Time).
    * *Identical Payload:* Ignore (Dedupe).
    * *Different Payload:* Update the existing record.
3.  **If new:** Insert as a new record.

### Thread Safety
The application handles concurrent requests using database transaction isolation:
* The `processBatch` method is annotated with `@Transactional`.
* This ensures that the read-modify-write cycle (Check ID -> Save) is atomic relative to the transaction context.
* We rely on the database's ACID properties rather than Java-level locks (`synchronized`) to ensure scalability across multiple instances.

## 3. Data Model
We use a single table `machine_events`:
* `eventId` (PK): Unique String
* `eventTime`: Instant (Used for query windows)
* `receivedTime`: Instant (Audit time)
* `machineId`: String (Indexable for lookups)
* `durationMs`: Long
* `defectCount`: Integer (-1 represents unknown)

## 4. Performance Strategy
To process 1000 events/sec:
* **Batch Processing:** We iterate through the batch inside a single transaction context, reducing connection overhead.
* **Efficient Filtering:** Validation logic (negative duration, future time) happens in-memory before touching the database.

## 5. How to Run
1.  Import as a Maven Project in Eclipse/IntelliJ.
2.  Run `BackendAssignmentApplication.java`.
3.  Server starts on `http://localhost:8080`.

### Endpoints
* `POST /events/batch`: Ingest JSON array of events.
* `GET /stats?machineId=X&start=Y&end=Z`: Retrieve aggregation stats.