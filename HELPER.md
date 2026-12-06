# Hands-on 2.2 · Switches, and a traceparent of your own

**Goal:** switch single instrumentations on and off, and see that the agent continues a trace you started yourself.
**Time:** ~10 min · **Starts from:** `solution/2.1-agent` · **This branch:** `solution/2.2-switches-traceparent`

> Read the hints first. Only scroll down to the solution if you're stuck.
> See every change at once: `git diff solution/2.1-agent solution/2.2-switches-traceparent -- initial`

---

## Step by step: hints

The pattern for every switch: `OTEL_INSTRUMENTATION_<NAME>_ENABLED=true|false`. The name comes from the
agent's list of supported libraries, in capitals, dashes become underscores. Only a restart is needed,
no rebuild: `docker compose up -d <service>`.

**1 · fulfillment: switch JDBC off, restart. What's gone?**
- In Kibana, fulfillment-service has a lot of tiny traces of their own, every second. Open one: what is it?
- Switch the JDBC instrumentation off in fulfillment-service's own `environment`.
- After the restart: the noise is gone. Is anything else gone? Look at the trace of a processed order.

**2 · Switch JDBC back on in fulfillment**
- Remove the variable again or comment it out, restart. Block 4 needs those spans.

**3 · inventory: switch the DataSource instrumentation on**
- `JDBC_DATASOURCE` is one of the few instrumentations that are **off** by default.
- After the restart, open a `POST /reservations` trace in inventory-service: what's new?

**4 · Send an order with your own traceparent**
- Build a `traceparent` header yourself: `00-<32 hex trace ID>-<16 hex parent ID>-01`.
  Pick something easy to find, e.g. a trace ID of all `a`s.
- Send it with a normal order (curl below), then search Kibana for your trace ID.

```bash
curl -X POST localhost:8080/orders -H 'Content-Type: application/json' \
  -H 'traceparent: 00-aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa-bbbbbbbbbbbbbbbb-01' \
  -d '{"customerId":"alice","lines":[{"sku":"KB-001","quantity":1}]}'
```

---

## Done when

| | What | Where |
|---|---|---|
| ✓ | Polling traces gone, **but so is the shipment INSERT** | fulfillment-service › Transactions / a processed order |
| ✓ | JDBC back on in fulfillment | the INSERT spans are back |
| ✓ | `getConnection` spans in inventory | a `POST /reservations` trace |
| ✓ | Your order under your trace ID | search `trace.id : aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa` |

---

## Solution

<details>
<summary>docker-compose.yml</summary>

```yaml
  inventory-service:
    environment:
      # ... DB_HOST, MQTT_HOST and the OpenTelemetry block from 2.1, then:
      OTEL_SERVICE_NAME: inventory-service
      # off by default: a span per connection taken from the pool
      OTEL_INSTRUMENTATION_JDBC_DATASOURCE_ENABLED: "true"

  fulfillment-service:
    environment:
      # ... DB_HOST, MQTT_HOST and the OpenTelemetry block from 2.1, then:
      OTEL_SERVICE_NAME: fulfillment-service
      # tried in step 1, left commented out: it also removes the shipment INSERT
      # OTEL_INSTRUMENTATION_JDBC_ENABLED: "false"
```

Apply with `docker compose up -d inventory-service fulfillment-service`, no `--build` needed.
</details>

<details>
<summary>What you should have noticed</summary>

- **Step 1:** the noise is db-scheduler polling its `scheduled_tasks` table, once a second, a JDBC span
  without a parent and so a trace of its own. With JDBC off, it disappears, and so does every other JDBC
  span in fulfillment, including the shipment `INSERT`. A switch works per library: all or nothing.
  For noise, sampling or a Collector are the better tools.
- **A switch only works in the service whose `environment` it's in.** Tried it on order-service? A
  `POST /orders` trace still shows SQL spans: inventory's (e.g. the `SELECT` on `stock_movement`), and after
  step 3 also inventory's `HikariDataSource.getConnection` spans. Click a span and check its service.
  order-service's own `OrderRepository.save` span stays too: it comes from the Spring Data instrumentation,
  a library with a switch of its own. Only the SQL statements below it are gone.
- **Step 3:** new `getConnection` spans (DataSource instrumentation) under each reservation.
- **Step 4:** order-service *continues* your trace instead of starting a new one: the agent extracts
  incoming traceparents for free. Kibana may say the parent span is missing. That's correct: it only
  existed in your curl.
</details>

---

## Common problems

| Symptom | Cause | Fix |
|---|---|---|
| Nothing changes after editing the compose file | Container not recreated | `docker compose up -d <service>` (compose recreates it when the environment changed) |
| Variable ignored | Typo in the name | Check the exact name; quote the value: `"true"` / `"false"` |
| JDBC off, but the trace still has SQL or `getConnection` spans | They belong to another service in the same trace (inventory) | Check the span's service: a switch only affects the service it's set for |
| Own trace ID not found | Invalid header: wrong lengths or not hex | 2 + 32 + 16 + 2 hex characters, separated by `-` |
| Own trace found, but "parent missing" | Correct behaviour | The parent `bbbb…` only exists in your curl |

---

## For the moderator

- Let people discover themselves that the INSERT disappears too. That's the point of step 1.
- The solution leaves JDBC **on** in fulfillment: block 4 needs fulfillment's INSERT spans.
- Opt-in mode exists too: `OTEL_INSTRUMENTATION_COMMON_DEFAULT_ENABLED=false`, then enable single ones.
- Next: hands-on 3.1 on branch `solution/3.1-annotations`.
