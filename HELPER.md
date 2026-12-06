# Hands-on 3.1 · Make the reservation visible

**Goal:** our own business methods in inventory-service show up as spans, with business attributes, with
two annotations and one environment variable.
**Time:** ~10 min · **Starts from:** `solution/2.2-switches-traceparent` · **This branch:** `solution/3.1-annotations`

> Read the hints first. Only scroll down to the solution if you're stuck.
> See every change at once: `git diff solution/2.2-switches-traceparent solution/3.1-annotations -- initial`

---

## Step by step: hints

**1 · inventory-service: add the annotations dependency**
- The artifact is `io.opentelemetry.instrumentation:opentelemetry-instrumentation-annotations`.
- Use the same version as the agent jar in `otel/` (2.34.0). The versions live in `gradle/libs.versions.toml`.
- It only contains the annotations. Don't add the SDK: the agent brings the implementation.

**2 · `@WithSpan` and `@SpanAttribute`**
- Where's the business logic of a reservation? `ReservationService.reserve`, and the call to the
  warehouse system: `WarehouseSystemClient.lockStock`.
- `@WithSpan` on a method creates a span per call. `@SpanAttribute("name")` on a parameter turns it into
  an attribute.
- Use our own namespace for business attributes: `app.order.id`, `app.sku`, `app.quantity`.

**3 · compose: a span without code**
- The purchase-limit check `StockMovementRepository.reservedInLastMinute` is a Spring Data interface
  method: no place for an annotation. The agent can still wrap it.
- Variable: `OTEL_INSTRUMENTATION_METHODS_INCLUDE`, format `fully.qualified.Class[method1,method2];Other[method]`.
- Only inventory-service needs it, so it goes into inventory's own `environment`.

**4 · Rebuild inventory, open a `POST /reservations` trace**
- Only inventory changed: `docker compose up -d --build inventory-service`.

**5 · Find a failed reservation: which call, which SKU?**
- About 3 % of reservations fail. Filter inventory-service's transactions for failures, or wait a minute.
- Which span is marked as an error? What's in its details?

---

## Check in Kibana

| | What | Where |
|---|---|---|
| ✓ | `reserve` and `lockStock` in the trace | inventory-service › Transactions › `POST /reservations` |
| ✓ | `reservedInLastMinute`, without code | same trace, under `reserve` |
| ✓ | `app.*` attributes on the spans | span details › `labels.app_sku`, `labels.app_quantity`, `labels.app_order_id` |
| ✓ | A failed `lockStock` with stack trace | filter for failed transactions |

---

## Solution

<details>
<summary>gradle/libs.versions.toml and inventory-service/build.gradle.kts</summary>

```toml
[versions]
# Keep in line with the Java agent jar in otel/ (downloaded in hands-on 2.1).
opentelemetry-instrumentation = "2.34.0"

[libraries]
opentelemetry-instrumentation-annotations = { module = "io.opentelemetry.instrumentation:opentelemetry-instrumentation-annotations", version.ref = "opentelemetry-instrumentation" }
```

```kotlin
dependencies {
    // Only the annotations: the Java agent brings the implementation.
    implementation(libs.opentelemetry.instrumentation.annotations)
}
```
</details>

<details>
<summary>ReservationService and WarehouseSystemClient</summary>

```java
@WithSpan
@Transactional
public Reservation reserve(@SpanAttribute("app.order.id") UUID orderId, List<ReservationLine> lines) {
```

```java
@WithSpan
public void lockStock(@SpanAttribute("app.sku") String sku,
                      @SpanAttribute("app.quantity") int quantity) {
```

Imports: `io.opentelemetry.instrumentation.annotations.WithSpan` and `…annotations.SpanAttribute`.
</details>

<details>
<summary>docker-compose.yml (inventory-service)</summary>

```yaml
      # Spans without touching the code. Restart, no rebuild.
      OTEL_INSTRUMENTATION_METHODS_INCLUDE: dev.otelworkshop.inventory.reservation.StockMovementRepository[reservedInLastMinute]
```
</details>

<details>
<summary>Step 5: what you should find</summary>

The failing `POST /reservations` from block 2, now with owners: `reserve` wraps the reservation,
`reservedInLastMinute` names the slow query (the purchase-limit check), and `lockStock` owns the two
seconds. It's marked as an error, with `WarehouseUnavailableException` and its stack trace in the span
details, and the SKU as `labels.app_sku`. There's no `UPDATE` of the product: the transaction rolled back.
</details>

---

## Common problems

| Symptom | Cause | Fix |
|---|---|---|
| `package io.opentelemetry.instrumentation.annotations does not exist` | Dependency missing or in the wrong module | Add it to `inventory-service/build.gradle.kts` |
| No new spans after the change | Image not rebuilt | `docker compose up -d --build inventory-service` |
| `reservedInLastMinute` span missing | Typo in the class name or format | Fully qualified class name, method in `[…]` |
| Attributes not found | Kibana shows custom attributes as `labels.*`, dots become underscores | Search `labels.app_sku` |
| Versions don't match the agent | Annotations newer than the agent | Same version as the agent jar in `otel/` |

---

## For the moderator

- `@WithSpan` is bytecode instrumentation by the agent, not a Spring proxy: it also works for calls inside
  the same class.
- Failed `lockStock` calls are ~3 % of reservations: filter for errors or let the load-generator run a minute.
- Fast finishers: switch off the `reserve` span without a rebuild,
  `OTEL_INSTRUMENTATION_OPENTELEMETRY_INSTRUMENTATION_ANNOTATIONS_EXCLUDE_METHODS: dev.otelworkshop.inventory.reservation.ReservationService[reserve]`
  (already in the compose file as a comment), restart, then switch it back.
- Next: hands-on 3.2 on branch `solution/3.2-baggage`.
