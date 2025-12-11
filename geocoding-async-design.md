# Asynchronous Geocoding — Design & Implementation Guide
Target stack:
- Backend: Java Spring Boot (REST API + services)
- Frontend: React (JavaScript)
- Goal: Asynchronously geocode addresses that are missing latitude/longitude, serve already-geocoded addresses immediately, queue the rest for processing, and push incremental updates to the frontend so markers appear as they are discovered.

What I’m providing
- A comprehensive design and implementation guide you can follow without AI help.
- Concepts you should understand.
- Architecture options and a recommended approach.
- Detailed implementation notes (DB design, message formats, queueing, worker behaviour).
- Spring Boot-specific guidance for both in-app and separate-service approaches.
- Frontend integration (WebSocket + SSE patterns) and example snippets.
- Operational concerns: retries, rate-limiting, idempotency, monitoring, testing.
- A step-by-step checklist you can follow.

Read this file top-to-bottom, or jump to the section list below.

Table of contents
- Problem summary
- High-level architectures (option A: in-app background worker, option B: separate service with message broker)
- Recommended architecture and rationale
- Domain and data model changes
- Queue design and message schema
- Worker design and behaviour (consumption, retries, idempotency)
- Geocoding provider integration best practices
- Controller & API changes (how to return immediate and pending results)
- Server push strategies (WebSocket / STOMP, SSE) + example snippets
- Frontend integration (React) + example snippets
- Concurrency, transactions, and locking
- Observability, testing, and deployments
- Security considerations
- Step-by-step implementation plan & checklist
- Appendix: code snippets and SQL examples

---

Problem summary
- You currently fetch and geocode on-demand when the user selects a country. This can block or delay the UI and cause missing markers.
- You want to:
  1. Return already geocoded rows immediately.
  2. Put non-geocoded rows in a queue for asynchronous processing.
  3. Dequeue and geocode them one-by-one (or in controlled parallel) and push incremental updates to the frontend without requiring the user to re-request.

Key constraints and requirements
- External geocoding APIs have rate limits and possible failures.
- You want a resilient solution: retries, backoff, deduplication.
- The UI should not require reloading: incremental marker addition.
- The solution should scale (multiple workers possible).
- You may prefer a single app vs separate microservice — both are valid.

---

High-level architectures

Option A — In-app background worker (single application)
- Use a background thread, scheduled job, or Spring Batch job inside the existing Spring Boot app.
- Enqueue addresses by setting DB status when they are discovered or via REST endpoint.
- Background worker polls DB/queue, geocodes, updates DB, emits a server-push event to connected clients.

Pros:
- Simpler to implement and deploy.
- No additional infrastructure required.
- Easier local testing.

Cons:
- Tighter coupling — scaling the worker requires scaling the entire application.
- If backend restarts, in-progress work may be affected unless handled carefully.
- Limits isolation (can compromise API responsiveness if worker is resource-heavy).

Option B — Separate geocoding microservice + message broker
- When an address is detected as missing coordinates, publish a message to a message broker (e.g., RabbitMQ, Kafka, AWS SQS).
- A dedicated geocoding service subscribes and processes messages.
- After success, the geocoder updates the central database (or emits an event) and the API service publishes a server push notification for the updated address.

Pros:
- Clear separation of concerns. Geocoding can scale independently.
- Better resilience and operational control.
- Natural integration with retries and DLQs.

Cons:
- Requires additional infrastructure (broker, service).
- Slightly more complex setup and deployment.

Recommendation
- Start with Option A if you want to implement quickly and don't expect high volume.
- Move to Option B when: rate limits become a bottleneck, you need to scale workers independently, or you want improved fault tolerance.
- Build interfaces with good separation so migrating from Option A to B later is straightforward. Design the enqueue/dequeue interaction through a repository/service interface (so the backing implementation can swap from DB poll to message broker).

---

Domain & data model changes
You likely have an Address (or similar) table. Add fields that represent geocoding state and control processing.

Example SQL migration (Postgres):
```sql
ALTER TABLE address
ADD COLUMN latitude double precision,
ADD COLUMN longitude double precision,
ADD COLUMN geocode_status varchar(20) NOT NULL DEFAULT 'PENDING',
ADD COLUMN geocode_attempts integer NOT NULL DEFAULT 0,
ADD COLUMN geocode_last_attempt timestamptz,
ADD COLUMN geocode_provider_id varchar(255),
ADD COLUMN geocode_error text,
ADD COLUMN geocode_hash varchar(255),
ADD COLUMN version integer NOT NULL DEFAULT 0; -- for optimistic locking
```

Meaning of geocode_status:
- PENDING — needs geocoding (initial default)
- IN_PROGRESS — currently being processed by a worker
- SUCCESS — geocoded with lat/long
- FAILED — terminal failure or exceeded retries (you may also use RETRYABLE)
- SKIPPED — excluded for manual reasons

geocode_hash: canonical address string hashed (for deduplication/caching results)

Notes:
- Use a version column for optimistic locking (or use DB row-level locks when dequeuing).
- Consider indexing geocode_status + country for quick selection.
- If you expect many rows, consider a lightweight message queue table separate from address table to avoid table bloat or performance issues.

---

Queue design and message schema

Approach A (DB-poll queue)
- Mark address geocode_status=PENDING.
- Worker queries a few rows: UPDATE address SET geocode_status='IN_PROGRESS' WHERE id IN (subselect... ) RETURNING *
- This prevents duplicate workers processing the same rows.
- Pros: No external queue infra.
- Cons: Polling overhead; careful transaction control needed.

Approach B (Message broker)
- When marking PENDING, send a message to broker with minimal payload:
  - addressId
  - canonicalAddress (for caching/memo)
  - country
  - optional priority
- Worker receives, processes, and updates DB.

Example JSON message:
```json
{
  "addressId": 12345,
  "canonical": "Acme St 10, 10115 Berlin, Germany",
  "country": "DE",
  "timestamp": "2025-11-26T12:00:00Z"
}
```

Message-level considerations:
- Keep messages small; persist master data in the DB.
- Include a canonical field (string) so worker can compute cache key locally and avoid extra DB fetch if appropriate.
- If using Kafka, include a key (e.g. addressId) for partitioning.

Dead-letter queue (DLQ)
- Configure DLQ for messages that exceed retry attempts.
- On a DLQ event, optionally write to DB as FAILED and alert.

---

Worker design and behaviour

High-level steps
1. Dequeue / select an address (atomically mark IN_PROGRESS).
2. Fetch latest address row from DB (if message contained only id).
3. Compute canonical address and check geocode cache (in-memory or Redis).
4. Call geocoding provider with rate-limit and retry logic.
5. On success:
   - Update DB: set latitude, longitude, geocode_status=SUCCESS, provider metadata, reset attempts, updated_at.
   - Publish update event (so frontend receives push notification).
6. On retryable failure:
   - increment geocode_attempts, set geocode_last_attempt, maybe set status back to PENDING or to RETRYABLE.
   - Requeue or rely on broker retry/visibility timeout.
7. On permanent failure:
   - Set geocode_status=FAILED, write error message, send alert if needed.
8. Make processing idempotent: if the same address is processed twice, the final DB state should be consistent.

Idempotency and deduplication
- Use geocode_hash (canonical normalized address) as the dedupe key. If a worker sees that another row with same geocode_hash is already geocoded, copy lat/lon instead of calling external API.
- When updating DB, use conditional updates (e.g., update where geocode_status IN ('PENDING','IN_PROGRESS')) or compare updated_at/version.

Concurrency & locking (DB polling)
- Snapshot select + UPDATE ... WHERE id = X AND geocode_status='PENDING' — ensure only one worker sets IN_PROGRESS.
- For batch dequeues: use SELECT FOR UPDATE SKIP LOCKED (Postgres) in a transaction:
  - BEGIN;
  - SELECT id FROM address WHERE geocode_status='PENDING' AND country='DE' FOR UPDATE SKIP LOCKED LIMIT 10;
  - UPDATE address SET geocode_status='IN_PROGRESS' WHERE id IN (...);
  - COMMIT;
- SKIP LOCKED prevents multiple workers from reading same row.

Rate limiting & throttling
- Implement client-side throttling to the geocoding provider. Techniques:
  - Token bucket algorithm.
  - Fixed concurrency (N parallel calls).
  - Delay between requests.
- For multiple worker instances, central rate-limiting is recommended (e.g., a Redis token bucket shared across workers or dedicate a single geocoding service that is the only unit interacting with the provider).

Retry/backoff strategy
- Use exponential backoff with jitter (e.g., initial=500ms, multiplier=2, max=60s).
- For non-retryable errors (e.g., 4xx except rate-limited 429), consider marking FAILED.
- Respect Retry-After header for 429 responses.

Batching
- Some geocoding providers support batch endpoints. If available and allowed, batch multiple addresses in one request to reduce rate usage.

Caching
- Cache geocoding results keyed by geocode_hash. Use Redis or local cache for short TTL.
- Useful: if two addresses are identical (or very similar) you can copy results and avoid redundant calls.

---

Geocoding provider integration best practices
- Normalize addresses before sending (lowercase, remove punctuation, consistent formatting).
- Use a canonicalization function to compute geocode_hash.
- Respect provider terms and rate-limits.
- Log both requests and responses for troubleshooting (sanitized, avoid leaking PII).
- Consider multiple providers (fallback) if primary fails. Implement provider abstraction with implementations: GoogleMapsGeocoder, NominatimGeocoder, etc.
- Monitor usage to avoid unexpected bills.

---

Controller & API changes (server side)
Goal: When frontend requests addresses for a country, return:
- rows with lat/lon already present
- rows without lat/lon marked as pending (so client knows they will arrive later)
- ideally, return a subscription id or use a predictable topic path for push updates

API response model example:
```json
{
  "country": "DE",
  "addresses": [
    {
      "id": 1,
      "street": "Acme St 10",
      "city": "Berlin",
      "latitude": 52.5200,
      "longitude": 13.4050,
      "geocodeStatus": "SUCCESS"
    },
    {
      "id": 2,
      "street": "Somewhere 5",
      "city": "Munich",
      "latitude": null,
      "longitude": null,
      "geocodeStatus": "PENDING"
    }
  ],
  "pendingCount": 123
}
```

When user requests a country:
- Query DB for all addresses in country.
- Separate into geocoded vs pending.
- Optionally: automatically enqueue pending ones (if they are not already PENDING).
  - This is the place to add message-broker publish or set geocode_status=PENDING for DB poll worker.
- Then return the mixed result above.

Important:
- Provide stable identifiers (address id) to match incoming push updates.

---

Server push strategies (how to "send data to the front end" without a request)

You need the backend to notify clients as addresses are geocoded. Common patterns:

1) WebSocket + STOMP (recommended for exact event routing and rooms)
- Spring support: Spring WebSocket + STOMP + SimpMessagingTemplate.
- Frontend: SockJS + @stomp/stompjs library (or vanilla WebSocket).
- Advantages: bidirectional channel, presence, can target topics (e.g., /topic/country/DE or /user/queue/updates).

2) Server-Sent Events (SSE)
- Simple one-way push from server to client (HTTP EventSource).
- Spring: SseEmitter or reactive SseEmitter.
- Advantages: simple and works well for many clients; less overhead than WS for one-way events.
- Disadvantage: not as easy to scale with multiple backend instances behind load balancers unless sticky sessions or shared broker are used.

3) Polling (fallback)
- Periodic client polling to fetch updates.
- Advantages: simplest to implement; works without socket infra.
- Disadvantages: latency and extra load.

Which to choose?
- If you want real-time and intuitive push: WebSocket + STOMP is a good choice.
- If you only need one-way updates and want simpler client code, SSE is fine.
- If you may have many clients but low update rate, SSE may be simpler.

Examples below: both STOMP (Spring) and SSE (Spring) snippets.

Spring WebSocket + STOMP (server) outline
- Configure WebSocket endpoint and message broker:

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
  @Override
  public void configureMessageBroker(MessageBrokerRegistry config) {
      config.enableSimpleBroker("/topic", "/queue"); // for simple apps; use full-featured broker (RabbitMQ) in prod
      config.setApplicationDestinationPrefixes("/app");
  }

  @Override
  public void registerStompEndpoints(StompEndpointRegistry registry) {
      registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
  }
}
```

- When geocode succeeds, publish an event:
```java
@Service
public class GeocodeNotifier {
  private final SimpMessagingTemplate template;
  public GeocodeNotifier(SimpMessagingTemplate template) { this.template = template; }

  public void notifyAddressUpdated(AddressDto dto) {
    String destination = "/topic/addresses/country/" + dto.getCountry();
    template.convertAndSend(destination, dto);
  }
}
```

Client subscribes to `/topic/addresses/country/DE` and adds markers as events arrive.

SSE (server) outline (Spring MVC)
- Maintain a registry of SseEmitters per country (or per user).
- When update occurs, find emitters for country and send event.

Controller snippet:
```java
@RestController
public class SseController {
  private final Map<String, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

  @GetMapping("/sse/country/{country}")
  public SseEmitter streamCountry(@PathVariable String country) {
    SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
    emitters.computeIfAbsent(country, k -> new CopyOnWriteArrayList<>()).add(emitter);
    emitter.onCompletion(() -> emitters.get(country).remove(emitter));
    emitter.onTimeout(() -> emitters.get(country).remove(emitter));
    return emitter;
  }

  // Call this from worker
  public void publish(UpdateDto dto) {
    List<SseEmitter> list = emitters.get(dto.getCountry());
    if (list != null) {
      for (SseEmitter emitter : list) {
        try { emitter.send(SseEmitter.event().data(dto)); }
        catch (Exception e) { list.remove(emitter); }
      }
    }
  }
}
```

Notes:
- Use a shared push mechanism if you run multiple instances (e.g., use Redis pub/sub to broadcast between instances).

---

Frontend (React) integration

Basic flow:
1. Fetch addresses for country (GET /api/addresses?country=DE).
2. Render markers for addresses with lat/lon.
3. Subscribe to server push for that country (WebSocket STOMP or SSE).
4. On incoming update message, update local state and add marker.

STOMP + React example outline (using @stomp/stompjs and sockjs-client):
```js
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const client = new Client({
  webSocketFactory: () => new SockJS('https://api.example.com/ws'),
  debug: (msg) => console.log(msg),
  onConnect: () => {
    client.subscribe('/topic/addresses/country/DE', message => {
      const dto = JSON.parse(message.body);
      // update marker state
    });
  }
});

client.activate();
```

SSE example using EventSource:
```js
const es = new EventSource(`/sse/country/DE`);
es.onmessage = (ev) => {
  const dto = JSON.parse(ev.data);
  // update marker state
};
es.onerror = () => { es.close(); /* maybe reconnect with backoff */};
```

Notes:
- Keep a map keyed by address id so updates replace or augment existing marker.
- If the address list can be huge, consider virtualized list and paging.
- Add visual indicators for pending addresses (e.g., faded marker or spinner) until coordinates arrive.

UX tips:
- When user selects a country, show already geocoded markers immediately.
- Show a "geocoding in progress" badge or a progress counter for pending ones.
- Optionally offer a "refresh" button, but with server push this should be unnecessary.

---

Concurrency, transactions, and locking (detailed)

DB poll method (Postgres) using SKIP LOCKED:
- Worker transaction:
  - BEGIN;
  - SELECT id FROM address WHERE geocode_status='PENDING' AND country='DE' FOR UPDATE SKIP LOCKED LIMIT 1;
  - If row found, UPDATE address SET geocode_status='IN_PROGRESS' WHERE id = :id;
  - COMMIT;
- Then process outside the transaction (so locks are released while calling external provider).
- After processing, update row with results (use WHERE id = :id AND geocode_status='IN_PROGRESS' to avoid race).

Edge cases:
- Worker crashes after setting IN_PROGRESS — add a watchdog: rows stuck in IN_PROGRESS longer than N minutes are considered timed-out and returned to PENDING (or a separate RETRYABLE state). Consider storing geocode_last_attempt and use that to detect stale IN_PROGRESS.

Broker method:
- Let broker handle visibility timeout. After worker picks message, if the worker dies, broker will re-deliver after visibility timeout.
- Use DB updates to reflect processing state for visibility into pipeline.

Optimistic locking example:
- When updating final row, use WHERE id=:id AND version=:oldVersion to avoid lost updates; increment version on each successful update.

---

Observability, logging, monitoring, and alerts

Metrics to collect:
- Queue depth (pending addresses count)
- Processing rate (addresses/sec)
- Success/failure rates
- Average geocoding latency
- External provider error codes and rate-limit count
- Number of duplicates avoided by caching

Tools:
- Prometheus + Grafana for metrics
- ELK / Loki for logs
- Alerting: queue depth > threshold, high failure rate, provider 429 spikes

Tracing:
- Add trace IDs across requests and the worker pipeline (consider using OpenTelemetry).

Logging:
- Log input canonicalization, provider requests/responses, backoff delays, and eventual errors.
- Mask sensitive address PII in logs if necessary.

---

Testing strategies

Unit tests:
- Test the canonicalization function and geocode_hash generation.
- Mock the geocoding provider and assert behavior for success/retry/failure.

Integration tests:
- Use Testcontainers for Postgres and for RabbitMQ/Kafka if using broker.
- Simulate worker processing flow.

End-to-end tests:
- Spin up API and a worker and a test client subscribing to WebSocket/SSE.
- Assert that events arrive in the client after mock provider returns lat/lon.

Load tests:
- Validate rate limiting and concurrency under realistic address loads.

---

Security considerations
- Sanitize and validate address input before canonicalization.
- Authenticate websocket/SSE endpoint (JWT, session cookie).
- Authorize: Only deliver updates to authorized clients (e.g., country subscription only allowed for certain users).
- Limit payloads and validate message sizes.
- Ensure TLS for socket endpoints.
- Secure access to message broker and DB.

---

Deployment and scaling considerations
- For Option A (in-app worker) scale by running multiple app instances, but coordinate queue access carefully (use SKIP LOCKED or other coordination).
- For Option B separate service:
  - Scale worker instances independently.
  - Use a proper broker with DLQ support.
- If using in-memory push emitter (SSE), ensure that multiple backends can broadcast updates (use Redis pub/sub or broker to coordinate notifications across instances).

---

Step-by-step implementation plan & checklist

Phase 0 — Preparations
- [ ] Add DB columns for geocoding state (SQL migration).
- [ ] Add canonicalization function and geocode_hash computation code.
- [ ] Create Address DTO that includes geocodeStatus.

Phase 1 — Minimal synchronous behavior + queueing flag
- [ ] Modify country fetch API to:
    - return geocoded addresses immediately
    - return pending addresses with geocodeStatus=PENDING
    - (optionally) set geocode_status to PENDING for rows lacking lat/lon
- [ ] Add unit tests for API behavior.

Phase 2 — In-app worker (quick iteration)
- [ ] Implement a DB-poll worker using ScheduledExecutorService or Spring @Scheduled.
- [ ] Use SELECT FOR UPDATE SKIP LOCKED / UPDATE ... RETURNING pattern.
- [ ] Implement geocoding provider abstraction and a mock provider for testing.
- [ ] Implement rate limiting and retry/exponential backoff.
- [ ] Implement geocode cache (simple Redis or local).
- [ ] Implement push notifications (SimpMessagingTemplate for WebSocket or SseEmitter).
- [ ] Implement front-end subscription and incremental state update.
- [ ] Add observability: metrics, logs.

Phase 3 — Hardening
- [ ] Add DLQ or moved-to-FAILED handling after attempts threshold.
- [ ] Implement stale IN_PROGRESS recovery job.
- [ ] Add integration tests and load tests.
- [ ] Add security: auth for push endpoints.

Phase 4 — (Optional) Move to microservice with message broker
- [ ] Swap DB-polling worker for message broker:
    - On API fetch, publish messages for PENDING addresses.
    - Geocode microservice consumes, updates DB (or emits events).
- [ ] Configure broker, DLQ, visibility timeouts, and durable queues.
- [ ] Use Redis pub/sub or broker to broadcast push updates to all API instances.

Checklist for frontend
- [ ] Fetch country addresses and render geocoded markers immediately.
- [ ] Subscribe to an updates channel for the selected country.
- [ ] Update map state when receiving events (add/modify markers).
- [ ] Show progress/indicator for pending items.

---

Appendix: code snippets and SQL examples

1) SQL migration (Postgres)
```sql
ALTER TABLE address
ADD COLUMN latitude double precision,
ADD COLUMN longitude double precision,
ADD COLUMN geocode_status varchar(20) NOT NULL DEFAULT 'PENDING',
ADD COLUMN geocode_attempts integer NOT NULL DEFAULT 0,
ADD COLUMN geocode_last_attempt timestamptz,
ADD COLUMN geocode_error text,
ADD COLUMN geocode_hash varchar(255),
ADD COLUMN version integer NOT NULL DEFAULT 0;
CREATE INDEX idx_address_geocode_status_country ON address (geocode_status, country);
```

2) Canonicalization example (Java)
```java
public class AddressCanonicalizer {
  public static String canonical(String street, String city, String postal, String country) {
    return (street + ", " + postal + " " + city + ", " + country)
           .toLowerCase()
           .replaceAll("[^a-z0-9\\s]", "")
           .replaceAll("\\s+", " ")
           .trim();
  }

  public static String hash(String canonical) {
    return DigestUtils.sha256Hex(canonical); // commons-codec or apache commons
  }
}
```

3) Worker pseudocode (DB polling)
```java
while (running) {
  // atomically acquire one item
  List<Long> ids = jdbcTemplate.queryForList(
    "SELECT id FROM address WHERE geocode_status='PENDING' FOR UPDATE SKIP LOCKED LIMIT 1", Long.class);
  if (ids.isEmpty()) { sleep(pollDelay); continue; }

  Long id = ids.get(0);
  jdbcTemplate.update("UPDATE address SET geocode_status='IN_PROGRESS' WHERE id = ?", id);

  Address addr = addressRepository.findById(id);
  try {
    GeocodeResult result = geocoder.geocode(addr.getCanonical());
    addressRepository.updateCoordinates(id, result.getLat(), result.getLon(), "SUCCESS", 0, null, providerId);
    notifier.notifyAddressUpdated(...);
  } catch (RetryableException e) {
    // increment attempts, set back to PENDING or leave to broker retry logic
    addressRepository.incrementAttempt(id);
    // sleep/backoff
  } catch (NonRetryableException e) {
    addressRepository.markFailed(id, e.getMessage());
  }
}
```

4) Spring WebSocket publisher example (see WebSocketConfig earlier)
- Use SimpMessagingTemplate.convertAndSend("/topic/addresses/country/" + country, dto)

5) React + SSE minimal:
```js
useEffect(() => {
  const es = new EventSource(`/sse/country/${country}`);
  es.onmessage = e => {
    const dto = JSON.parse(e.data);
    setAddresses(prev => {
      const map = new Map(prev.map(a => [a.id, a]));
      map.set(dto.id, {...map.get(dto.id), ...dto});
      return Array.from(map.values());
    });
  };
  es.onerror = () => {
    es.close();
    // consider reconnect logic with backoff
  };
  return () => es.close();
}, [country]);
```

---

Common gotchas & pitfalls
- Forgetting to mark rows back from IN_PROGRESS if worker crashes.
- Not doing canonicalization causing duplicate external calls and extra costs.
- Not implementing rate-limit across multiple worker instances (leading to provider 429s).
- Using SseEmitter without a mechanism to broadcast across multiple backend instances (causes missing notifications for some clients in multi-instance setups).
- Long polling DB causing excessive CPU; use SKIP LOCKED and efficient queries.
- Relying solely on in-memory caches when scaling horizontally — use Redis for shared caching.

---

Final notes and next steps
- If you want, I can:
  - Generate Spring Boot code templates (Repository, Service, Worker, WebSocket config).
  - Create React examples with SockJS/STOMP.
  - Draft SQL migration file and unit/integration test scaffolding.
- To proceed on code scaffolding, tell me whether you'd prefer:
  - Option A: in-app worker with DB-polling, or
  - Option B: separate geocoder microservice with RabbitMQ/Kafka.

Good luck implementing this; follow the checklist and consider adding observability early so you can tune rate limits and retries when the system sees real load.
