# Shop landscape: starting point

A small online shop made of three Spring Boot services. It runs, it works, and it has
**no observability at all** beyond plain console logs. That's what we change in this workshop.

## Architecture

```mermaid
flowchart LR
    LG[load-generator] -->|HTTP| OS[order-service :8080]
    OS -->|HTTP<br/>generated client| IS[inventory-service :8081]
    OS -->|MQTT 5<br/>shop/orders/created| MQ[(HiveMQ)]
    MQ --> FS[fulfillment-service :8082]
    FS -->|db-scheduler<br/>dispatch-shipment task| FS
    FS -->|MQTT 5<br/>shop/shipments/dispatched| MQ
    MQ --> OS
    OS --> PG[(Postgres)]
    IS --> PG
    FS --> PG
```

1. A customer places an order (`POST /orders`) at the **order-service**.
2. The order-service reserves stock synchronously via the **inventory-service** (`POST /reservations`).
   The inventory-service checks a per-minute purchase limit, books the stock and locks it in the
   (simulated) warehouse management system.
3. The order-service stores the order and publishes an `OrderCreatedEvent` via MQTT.
4. The **fulfillment-service** consumes the event, creates a shipment and schedules a
   `dispatch-shipment` task with [db-scheduler](https://github.com/kagkarlsson/db-scheduler).
5. A few seconds later the task books a pickup with the (simulated) carrier API, retrying with
   exponential backoff on failure, and publishes a `ShipmentDispatchedEvent`.
6. The order-service consumes that event and marks the order as `SHIPPED`.

A recurring `shipment-reconciliation` task reports shipments that are stuck in `PENDING`.

## API first

All REST endpoints are generated from **OpenAPI 3.1** specifications with the
[openapi-generator](https://openapi-generator.tech) Gradle plugin during the build:

| Service | Spec | Generated |
|---|---|---|
| order-service | `order-service/src/main/resources/openapi/order-api.yaml` | `OrdersApi` interface (implemented by `OrderController`) |
| order-service | `inventory-service/.../openapi/inventory-api.yaml` | `ReservationsApi` HTTP interface **client** |
| inventory-service | `inventory-service/src/main/resources/openapi/inventory-api.yaml` | `ProductsApi`, `ReservationsApi` |
| fulfillment-service | `fulfillment-service/src/main/resources/openapi/fulfillment-api.yaml` | `ShipmentsApi` |

Each operation carries ownership metadata as specification extensions (`x-feature`, `x-team`).
We will use them later in the workshop.

> **Why not OpenAPI 3.2?** It's the latest version of the specification (Sept 2025), but the
> openapi-generator doesn't support it yet (the parser rejects `openapi: 3.2.0`). We'll revisit
> this once [openapi-generator#22728](https://github.com/OpenAPITools/openapi-generator/issues/22728) is done.

## Project layout

```
initial/
├── shop-messaging/        shared MQTT 5 client wrapper (HiveMQ) and event contracts
├── order-service/         orders, inventory client, shipment listener
├── inventory-service/     products, stock reservations
├── fulfillment-service/   shipments, db-scheduler tasks
├── load-generator/        shell script that simulates shoppers
├── infra/postgres/        creates one database per service
├── infra/kibana/          one-off setup: Discover data views
├── otel/                  the OpenTelemetry Java agent, downloaded in hands-on 2.1 (not in git)
├── buildSrc/              shared Gradle conventions (Java, Spring Boot service, OpenAPI generation)
├── gradle/                version catalog (libs.versions.toml) and the Gradle wrapper
├── settings.gradle.kts    the four modules of the build
├── Dockerfile             builds any of the services (--build-arg SERVICE=...)
└── docker-compose.yml     the whole landscape incl. Elastic Observability
```

Build locally with `./gradlew build`; every service ends up as `<service>/build/libs/<service>.jar`.

## Prerequisites

- Docker with **at least 6 GB of memory** available (Elasticsearch + Kibana need most of it)
- JDK 21 and an IDE for working on the code. The build itself runs inside Docker, so a local
  Gradle installation isn't needed (`./gradlew` is included).

## Run it

```bash
docker compose up -d --build
```

The first start pulls about 3 GB of images. After that the landscape is up in about a minute.
The `load-generator` starts automatically and places a few orders per second.

| What | URL |
|---|---|
| order-service | http://localhost:8080/orders |
| inventory-service | http://localhost:8081/products |
| fulfillment-service | http://localhost:8082/shipments |
| Kibana | http://localhost:5601 (Discover data views *Logs (all services)* and *Traces (all services)* are created automatically) |
| APM Server (OTLP intake) | http://localhost:8200 |
| Postgres | `localhost:5432`, one database per service: `orders`, `inventory`, `fulfillment` (user = password = database name) |
| HiveMQ (MQTT 5) | `localhost:1883` |

> Ports 5432 and 1883 must be free. Stop local Postgres or MQTT brokers before starting the landscape.

> Kibana stays at `health: starting` and the browser never loads? Check
> `curl -s 'localhost:9200/_cluster/health?pretty'`: if it's `red`, Docker's disk is probably almost full.
> The compose file already tells Elasticsearch to ignore its disk watermarks, but with only a few GB left
> you'll run out anyway: free space with `docker system prune` or give Docker more disk.

Try it:

```bash
curl -s -X POST localhost:8080/orders -H 'Content-Type: application/json' \
  -d '{"customerId":"alice","lines":[{"sku":"KB-001","quantity":1}]}'

curl -s 'localhost:8080/orders?status=SHIPPED&limit=5'
curl -s localhost:8081/products
docker compose logs -f order-service fulfillment-service
```

Stop it with `docker compose down`. This also resets all data.

## Observability today

Open Kibana → *Observability* → *Applications*: nothing there. Our only insight into the system is
the console logs of three services, without any way to connect a log line in the order-service to
the shipment it eventually caused in the fulfillment-service.

Some orders fail with `502`, some never seem to ship, and placing an order feels slow. Why? With
the current setup, that's hard to answer. Let's fix that.

## Hands-on solutions

Every hands-on has its own branch with the finished solution and a `HELPER.md` that walks you
there step by step: hints first, the full solution after, and what you should see in Kibana.
Each branch builds on the previous one.

| Block · hands-on | Branch |
|---|---|
| 2 · 1 Add the agent | `solution/2.1-agent` |
| 2 · 2 Switches, and a traceparent of your own | `solution/2.2-switches-traceparent` |
| 3 · 1 Make the reservation visible | `solution/3.1-annotations` |
| 3 · 2 Carry the customer along | `solution/3.2-baggage` |
| 4 · 1 Spans for publish and process | `solution/4.1-spans` |
| 4 · 2 Inject and extract | `solution/4.2-propagation` |

Stuck? `git diff main solution/2.1-agent` shows exactly what changed, or
`git switch solution/2.1-agent` to continue from the solution.
# otel-backup
