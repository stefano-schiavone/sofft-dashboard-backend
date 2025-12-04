```markdown
# Asynchronous Background Geocoding — Implementation Guide (In-app Background Thread)

Goal
- Implement a continuously-running background worker inside your existing Spring Boot backend that:
  - Maintains a queue of addresses that were fetched but lack latitude/longitude.
  - Dequeues items and geocodes them (respecting rate limits & retries).
  - Updates the DB when coordinates are found.
  - Notifies connected frontend clients (React) incrementally so markers appear as soon as a row is geocoded.

Scope & assumptions
- You asked specifically for an in-app background thread (not a separate microservice).
- Backend: Spring Boot (Java).
- Frontend: React (JavaScript) — will receive push updates via WebSocket (STOMP) or SSE; I'll include both options.
- DB: PostgreSQL (SQL examples assume Postgres features like SELECT ... FOR UPDATE SKIP LOCKED).
- Geocoding provider: third-party HTTP API (Google, Nominatim, etc.). We'll keep the provider pluggable via an interface.
- Focus is practical, with code snippets, migration SQL, and design choices to follow.

What I'm delivering here
- Architecture overview tuned to your choice.
- DB schema / migration suggestions.
- Queue design (in-memory + DB-backed coordination) and why to choose this hybrid for safety.
- Background worker design with full lifecycle (acquire row, process, update, notify).
- Two push-notify options for frontend (WebSocket STOMP recommended; SSE alternative included).
- Java Spring Boot snippets for Repository, Service, Worker, Geocoder, Notifier.
- Rate-limiting, retries, backoff, idempotency, stuck-job recovery.
- Testing, observability, and deployment considerations.
- Step-by-step implementation checklist.

Quick architecture summary (what you'll build)
1. When a user requests addresses (e.g., country=DE), the controller returns:
   - Immediately: addresses that already have lat/lon.
   - Also: addresses lacking lat/lon but with geocode_status=PENDING (to show pending markers or counters).
2. The controller or service *ensures* any missing coordinates are enqueued (by marking rows PENDING if not already).
3. An in-app background worker thread constantly polls the DB for PENDING addresses (using SELECT ... FOR UPDATE SKIP LOCKED), marks them IN_PROGRESS, releases DB locks, then calls the geocoding provider.
4. On success, worker updates DB (latitude/longitude, geocode_status=SUCCESS) and publishes an update event to clients via WebSocket or SSE.
5. On retryable failure, increment attempts and requeue (status → PENDING or leave as IN_PROGRESS but with timestamp). On permanent failure, mark FAILED.
6. A watchdog job reclaims stale IN_PROGRESS rows (e.g., older than X minutes) and resets them to PENDING.

Why in-app + DB-poll hybrid (recommended for your preference)
- Simplicity: no external message broker required.
- Safety: DB is the single source of truth; rows are persisted and not lost on app restart.
- Concurrency: Use SKIP LOCKED to let multiple app instances cooperate.
- Smooth migration path: The enqueue API is a single place — later you can swap DB enqueue to publish to a broker if needed.

Detailed design and implementation

1) Database changes (migration)
Add fields to your addresses table to track geocoding state, attempts, etc.

Example migration (Postgres):
```sql
ALTER TABLE address
ADD COLUMN latitude double precision,
ADD COLUMN longitude double precision,
ADD COLUMN geocode_status varchar(20) NOT NULL DEFAULT 'PENDING',
ADD COLUMN geocode_attempts integer NOT NULL DEFAULT 0,
ADD COLUMN geocode_last_attempt timestamptz,
ADD COLUMN geocode_error text,
ADD COLUMN geocode_provider varchar(255),
ADD COLUMN geocode_hash varchar(255),
ADD COLUMN geocode_acquired_at timestamptz,
ADD COLUMN geocode_version integer NOT NULL DEFAULT 0;

CREATE INDEX idx_address_geocode_status_country ON address (geocode_status, country);
CREATE INDEX idx_address_geocode_hash ON address (geocode_hash);
```

Field semantics:
- latitude / longitude: coordinates (nullable).
- geocode_status: PENDING | IN_PROGRESS | SUCCESS | FAILED
- geocode_attempts: count of attempts
- geocode_last_attempt: timestamp
- geocode_error: last error message (optional)
- geocode_provider: id/name of provider that gave the lat/lon
- geocode_hash: canonical normalized address hash (for dedupe & cache)
- geocode_acquired_at: when a worker set IN_PROGRESS — used for reclaiming stuck tasks
- geocode_version: optimistic lock counter (optional)

2) Canonicalization and hashing
Write a deterministic function to normalize an address to a canonical string and compute a hash. This reduces duplicate calls.

Java sample:
```java
public class AddressCanonicalizer {
    public static String canonical(String street, String postal, String city, String country) {
        String raw = String.format("%s, %s %s, %s", street, postal, city, country);
        String cleaned = raw.toLowerCase()
                            .replaceAll("[^a-z0-9\\s]", " ")
                            .replaceAll("\\s+", " ")
                            .trim();
        return cleaned;
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(dig);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
```

When saving or returning addresses, compute and persist geocode_hash.

3) Queue strategy & worker acquisition
Use "DB-backed queue with SKIP LOCKED" pattern.

Worker acquisition sequence (Postgres):
- Start transaction.
- SELECT id FROM address WHERE geocode_status = 'PENDING' ORDER BY id FOR UPDATE SKIP LOCKED LIMIT :batch;
- For each id, UPDATE address SET geocode_status='IN_PROGRESS', geocode_acquired_at = now(), geocode_last_attempt = now() WHERE id = :id AND geocode_status='PENDING';
- Commit transaction.
- Process entries outside transaction (so DB locks are released while calling provider).

Why this works:
- SKIP LOCKED prevents multiple workers from picking the same rows.
- IN_PROGRESS flag + acquired_at gives visibility and reclamation capability.

4) Worker lifecycle (pseudo + Java-like)
High-level loop steps:
- Loop forever (or until shutdown).
- Query for N pending rows using SELECT FOR UPDATE SKIP LOCKED (transactional).
- For each acquired row:
  - Fetch full address data.
  - If canonical hash exists, check quick cache (optional Redis or local LRU).
  - If cached geocode exists from same hash, copy lat/lon and mark SUCCESS — publish update.
  - Else call geocoding provider with rate limiting.
  - On success: update DB, set SUCCESS, publish event.
  - On retryable failure: increment attempts, set geocode_last_attempt, set back to PENDING or use exponential backoff per-row.
  - On permanent failure or attempts exceed threshold: set FAILED and persist error.
- Sleep if no rows found, using a small backoff to avoid tight loop.

Java skeleton (simplified):
```java
@Service
public class GeocodeWorker {

    private final AddressRepository repo;
    private final Geocoder geocoder;
    private final Notifier notifier;
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    @PostConstruct
    public void start() {
        executor.scheduleWithFixedDelay(this::runOnce, 0, 500, TimeUnit.MILLISECONDS);
    }

    @PreDestroy
    public void stop() {
        executor.shutdownNow();
    }

    public void runOnce() {
        List<Long> ids = repo.acquirePendingIds(10); // uses FOR UPDATE SKIP LOCKED + updates IN_PROGRESS
        if (ids.isEmpty()) {
            return;
        }
        for (Long id : ids) {
            try {
                processId(id);
            } catch (Exception e) {
                // log & ensure it will be retried or moved to FAILED
            }
        }
    }

    private void processId(Long id) {
        Address a = repo.findById(id).orElseThrow(...);
        // check if another concurrent process updated it
        if (!"IN_PROGRESS".equals(a.getGeocodeStatus())) return;
        // canonicalize and optionally check cache
        GeocodeResult r = geocoder.geocodeWithRateLimit(a);
        if (r.isSuccess()) {
            repo.markSuccess(id, r.getLat(), r.getLon(), r.getProvider());
            notifier.publish(a.getCountry(), id, r);
        } else if (r.isRetryable()) {
            repo.incrementAttemptAndResetToPending(id, r.getError());
        } else {
            repo.markFailed(id, r.getError());
        }
    }

}
```

5) Repository methods (JPA + native queries)
Key operations you need:
- acquirePendingIds(batchSize): SELECT FOR UPDATE SKIP LOCKED + UPDATE INTO IN_PROGRESS RETURNING ids (Postgres).
- markSuccess(id, lat, lon, provider): update coordinates and geocode_status=SUCCESS.
- incrementAttemptAndResetToPending(id, error): attempts++, geocode_last_attempt, set PENDING (or use backoff timestamp).
- markFailed
- reclaimStaleInProgress(threshold): reset IN_PROGRESS older than threshold.

Example native query for acquisition (JPA + JdbcTemplate makes this easier):
```sql
WITH cte AS (
  SELECT id FROM address
  WHERE geocode_status = 'PENDING'
  ORDER BY id
  FOR UPDATE SKIP LOCKED
  LIMIT :batch
)
UPDATE address
SET geocode_status = 'IN_PROGRESS', geocode_acquired_at = now(), geocode_last_attempt = now()
WHERE id IN (SELECT id FROM cte)
RETURNING id;
```

6) Rate limiting & throttling
Because the worker runs continuously, you must control calls to geocoding provider:

Options:
- Simple single-worker serializing calls with sleep/delays.
- Token bucket (local): keep a counter of allowed calls per second.
- Shared rate-limiting (optional): use Redis token bucket if multiple instances run.

Basic implementation: limit concurrency to N threads and add a sleep between calls to keep to provider quota. For single-thread worker, simply sleep for X ms after each call.

Exponential backoff on 429:
- If provider returns 429 with Retry-After header, respect it; requeue accordingly.
- Implement exponential backoff with jitter for retries: base * 2^attempts + random jitter.

7) Idempotency and deduplication
- Use geocode_hash canonical hash to detect identical addresses already geocoded. If a hash exists in the DB with SUCCESS, copy coordinates from that row instead of calling provider.
- When updating DB, always check WHERE geocode_status IN ('IN_PROGRESS') or use optimistic version to ensure you don't overwrite a concurrent update.

8) Stale IN_PROGRESS recovery (watchdog)
- Implement a scheduled task (runs every X minutes) that finds IN_PROGRESS rows with geocode_acquired_at older than threshold (e.g., 10 minutes) and resets them to PENDING and increments attempts. This handles worker crashes.

SQL example:
```sql
UPDATE address
SET geocode_status = 'PENDING'
WHERE geocode_status = 'IN_PROGRESS' AND geocode_acquired_at < now() - interval '10 minutes'
RETURNING id;
```

9) Publishing to frontend clients
Two main choices:

A) WebSocket + STOMP (recommended)
- Pros: scalable, easy topic routing (/topic/addresses/country/{country}), supported in Spring.
- Use SimpMessagingTemplate.convertAndSend(destination, payload) to notify.
- Client uses SockJS + @stomp/stompjs to subscribe and add markers instantly.

Server config (Spring Boot):
```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue"); // for testing only; prefer full broker for prod
        config.setApplicationDestinationPrefixes("/app");
    }
}
```

Publish example:
```java
@Service
public class Notifier {
    private final SimpMessagingTemplate template;
    public Notifier(SimpMessagingTemplate template) { this.template = template; }
    public void publishAddressUpdate(String country, AddressDto dto) {
        template.convertAndSend("/topic/addresses/country/" + country, dto);
    }
}
```

B) Server-Sent Events (SSE)
- Simpler but is one-way and has scaling caveats if you run multiple instances behind LB.
- Implement SseEmitter per-country registry (ConcurrentMap) and send events to all connected clients.
- To scale, use Redis pub/sub so events emitted on one instance are delivered to emitters on all instances.

10) Frontend integration (React)
- When user selects a country:
  - Fetch /api/addresses?country=DE — render lat/lon markers immediately.
  - Also connect to websocket subscription "/topic/addresses/country/DE" and add markers on incoming events.
- Store addresses as a Map<id, address> and update entries as events arrive.

React STOMP example:
```js
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

function connect(country, onMessage) {
  const client = new Client({
    webSocketFactory: () => new SockJS('/ws'),
    onConnect: () => {
      client.subscribe(`/topic/addresses/country/${country}`, msg => {
        onMessage(JSON.parse(msg.body));
      });
    },
  });
  client.activate();
  return client;
}
```

11) Error handling & retry semantics
- For each address:
  - retryable errors: network issues, 429 (rate limit), 5xx. Use exponential backoff and requeue.
  - permanent errors: 400-like responses (bad input) — mark FAILED and do not retry.
- Stop retrying after N attempts (e.g., 5). Mark FAILED and log/alert.

12) Observability & metrics
- Expose metrics via Micrometer:
  - addresses_pending_count
  - addresses_processed_total
  - geocode_success_total
  - geocode_failure_total
  - geocode_latency_seconds histogram
- Logs:
  - Log requests to geocoder (sanitized), provider responses, retry events.
- Alerts:
  - Pending queue depth > threshold
  - High failure rate
  - Frequent 429 responses

13) Testing
- Unit tests: canonicalization, repository methods (with in-memory DB), geocoder error handling.
- Integration tests: Testcontainers Postgres + Spring context + embedded mock geocoder server to simulate provider responses.
- E2E: Boot the app, start worker, simulate selection in frontend, assert events arrive via websocket or SSE.

14) Security
- Authenticate and authorize socket endpoints (use JWT or session cookie).
- Limit origin and CORS for sockets.
- Validate incoming address data if any endpoint accepts user input.
- Keep geocoding API key secure (no exposure to frontend).

15) Deployment & scaling notes
- The in-app worker will run in every app instance by default. If you want only one worker to run across all instances, you can use leader election (e.g., Spring Integration with Zookeeper, Kubernetes leader election, or a DB lock).
- If deploying multiple instances without leader election, ensure SKIP LOCKED safeguards duplication.
- For shared rate limit control across instances, use Redis token bucket.

16) Implementation checklist (step-by-step)
Phase A — DB + API
- [ ] Add DB migration and run on dev.
- [ ] Implement geocode_hash computation when saving addresses.
- [ ] Update controller to set geocode_status=PENDING for rows missing lat/lon when a country is fetched.
- [ ] Return geocode_status with addresses.

Phase B — Worker + Repo
- [ ] Implement repository acquisition query using FOR UPDATE SKIP LOCKED.
- [ ] Implement IN_PROGRESS -> processing -> SUCCESS/FAILED transitions.
- [ ] Implement GeocodeWorker with ScheduledExecutorService and graceful shutdown.
- [ ] Implement geocoding provider interface + simple mock for dev.

Phase C — Notifier & frontend
- [ ] Implement Notifier (SimpMessagingTemplate + WebSocket config) and test local subscriptions.
- [ ] Implement React subscription and incremental marker updates.

Phase D — Reliability
- [ ] Add rate-limiting logic and retry/backoff.
- [ ] Add watcher to reclaim stale IN_PROGRESS.
- [ ] Add cache/dedupe by geocode_hash (Redis optional).
- [ ] Add metrics & logging.

Phase E — Tests & hardening
- [ ] Create integration tests using Testcontainers.
- [ ] Add auth to websocket endpoints.
- [ ] Monitor & tune.

17) Example code snippets and patterns

Acquire + set IN_PROGRESS — JdbcTemplate approach:
```java
public List<Long> acquirePendingIds(int batch) {
    String sql = "WITH cte AS (" +
        "  SELECT id FROM address WHERE geocode_status = 'PENDING' ORDER BY id FOR UPDATE SKIP LOCKED LIMIT ? " +
        ") UPDATE address SET geocode_status = 'IN_PROGRESS', geocode_acquired_at = now(), geocode_last_attempt = now() " +
        "WHERE id IN (SELECT id FROM cte) RETURNING id";
    return jdbcTemplate.query(sql, new Object[]{batch}, (rs, i) -> rs.getLong("id"));
}
```

Mark success (JPA style):
```java
@Transactional
public void markSuccess(Long id, double lat, double lon, String provider) {
    int updated = jdbcTemplate.update(
      "UPDATE address SET latitude = ?, longitude = ?, geocode_status = 'SUCCESS', geocode_provider = ?, geocode_error = NULL, geocode_attempts = 0, geocode_version = geocode_version + 1 WHERE id = ?",
      lat, lon, provider, id);
    // handle updated == 0 as concurrency issue
}
```

Reclaim stale IN_PROGRESS:
```java
@Transactional
public int reclaimStale(Duration threshold) {
    String sql = "UPDATE address SET geocode_status = 'PENDING' WHERE geocode_status = 'IN_PROGRESS' AND geocode_acquired_at < now() - interval '? seconds'";
    // implement with correct placeholder and return updated count
}
```

18) Common pitfalls & how to avoid them
- Not using SKIP LOCKED: causes duplicate processing. Use SKIP LOCKED or a message broker.
- Blocking DB locks while calling external provider: do the acquisition in one short transaction and process outside of it.
- No stale-job reclaiming: worker crash will leave rows stuck. Implement watchdog.
- Not handling rate-limits across multiple instances: implement shared token bucket or restrict concurrency.
- Using per-instance in-memory cache for dedupe when multiple instances exist: use shared cache (Redis) or persist geocode_hash + lookup in DB.

19) Example configuration properties (samples)
application.yml
```yaml
geocode:
  worker:
    batch-size: 5
    poll-delay-ms: 500
    max-attempts: 5
    stale-minutes: 10
  provider:
    api-key: ${GEOCODE_API_KEY}
    requests-per-second: 5
websocket:
  enabled: true
```

20) Next steps (how to proceed)
- Implement DB migration and update existing address saves to compute geocode_hash.
- Implement repository acquisition method and test with small dataset.
- Implement a mock geocoder and a first-in-class worker that logs actions and updates DB.
- Add Notifier + simple React app to confirm end-to-end flow in dev.
- Add rate limiting, backoff, and reclaim logic.
- Solidify tests and add metrics.

Appendix: minimal end-to-end dev checklist
- Migrate DB locally.
- Seed some addresses with null lat/lon.
- Implement worker + mock geocoder that returns deterministic lat/lon given hash.
- Start backend, view logs showing worker processing rows.
- Start frontend, select country, confirm initial markers + incremental events create new markers.

---

If you want, I can:
- Provide concrete, full Java class files for AddressRepository (JdbcTemplate), GeocodeWorker, Geocoder interface and a MockGeocoder, Notifier (WebSocket), and sample React client code. Tell me whether you prefer STOMP/WebSocket or SSE for notifications and I will generate those concrete files next.
- Or I can split this guide into smaller, focused markdown files (DB, worker, notifier, frontend). Which would you prefer?

You're set to implement the in-app background thread solution — this guide gives you the code patterns, SQL, and checklist you'll need. Let me know whether you want the concrete Java and React files scaffolded next and which push method (WebSocket STOMP vs SSE) you prefer.
```
