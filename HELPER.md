# Hands-on 2.1 · Add the agent

**Goal:** all three services send traces, metrics and logs to Elastic, without changing a line of Java.
**Time:** ~15 min · **Starts from:** `main` · **This branch:** `solution/2.1-agent`

> Read the hints first. Only scroll down to the solution if you're stuck.
> See every change at once: `git diff main solution/2.1-agent -- initial`

---

## Step by step: hints

**1 · Download the agent into `otel/`**
- The agent is a single jar, `opentelemetry-javaagent.jar`, published with every release on GitHub:
  https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.34.0/opentelemetry-javaagent.jar
- Pin the version (2.34.0, it's part of the URL) instead of `latest`, so everybody runs the same agent.
- Put it into `initial/otel/`. Git ignores that folder, so the jar never ends up in a commit.

**2 · docker-compose.yml: make the jar visible and load it**
- The jar is on your laptop, the JVM runs in a container: mount the folder with `volumes:`, read-only is enough.
- The JVM loads an agent with `-javaagent:<path to jar>`, the path *inside* the container.
- You don't have to touch the `ENTRYPOINT`: every JVM reads the environment variable `JAVA_TOOL_OPTIONS`.
- All three services need both, the volume and the variable.

**3 · Set the necessary `OTEL_*` variables**
- Which variable decides *where* the data goes? What's its default, and does that default work
  inside a container? (Hint: inside a container, `localhost` is the container itself.)
- The APM Server in our compose file accepts OTLP on `apm-server:8200`, both `http/protobuf` and `grpc`.
- Every service needs its own `OTEL_SERVICE_NAME`. Everything else is the same in all three services:
  write the block once for order-service, then copy it into the other two and change the name.

**4 · Start it**
- `docker compose up -d` is enough, no `--build`: the images don't change. Compose sees the new
  configuration and recreates the three service containers.
- Give it a minute, then open Kibana → *Observability* → *Applications* → *Service inventory*.

**5 · Detective task: which span eats the time?**
- Open order-service → *Transactions* → `POST /orders`, sort by latency or pick a slow sample.
- Walk down the waterfall: which service, and which single span is the longest?

---

## Check in Kibana

| | What | Where |
|---|---|---|
| ✓ | Three services | Observability › Applications › Service inventory |
| ✓ | A `POST /orders` trace with JDBC spans | order-service › Transactions |
| ✓ | Log lines with a `trace.id` | Discover, or the *Logs* tab of a trace |
| ✓ | JVM metrics per service | service › *Metrics* |
| ✗ | fulfillment-service is **isolated** on the service map | Expected: MQTT isn't instrumented, that's block 4 |
| ✓ | The span that eats the time | the slowest `POST /orders` trace |

---

## Solution

<details>
<summary>Download (run in <code>initial/</code>)</summary>

```bash
curl -fL --create-dirs -o otel/opentelemetry-javaagent.jar \
  https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v2.34.0/opentelemetry-javaagent.jar
ls -lh otel/   # about 25 MB
```

No curl? Download it in the browser from the GitHub release page and save it as
`initial/otel/opentelemetry-javaagent.jar`.
</details>

<details>
<summary>docker-compose.yml (order-service; the other two get the same block with their own name)</summary>

```yaml
  order-service:
    environment:
      DB_HOST: postgres
      MQTT_HOST: hivemq
      INVENTORY_URL: http://inventory-service:8081
      JAVA_TOOL_OPTIONS: -javaagent:/otel/opentelemetry-javaagent.jar
      OTEL_SERVICE_NAME: order-service
      OTEL_EXPORTER_OTLP_ENDPOINT: http://apm-server:8200     # default: http://localhost:4318
      OTEL_EXPORTER_OTLP_PROTOCOL: http/protobuf               # default
      OTEL_TRACES_EXPORTER: otlp                               # default
      OTEL_METRICS_EXPORTER: otlp                              # default
      OTEL_LOGS_EXPORTER: otlp                                 # default
      OTEL_RESOURCE_ATTRIBUTES: service.namespace=shop,service.version=1.0.0,deployment.environment.name=workshop
      OTEL_SDK_DISABLED: "false"                               # default
    volumes:
      - ./otel:/otel:ro
```
</details>

<details>
<summary>Step 5: the span that eats the time</summary>

In a slow `POST /orders` trace, inventory-service's `POST /reservations` takes most of the time, and
inside it one `SELECT` on `stock_movement` dominates: the purchase-limit check. We only *find* it
here; why it's slow is the moderator's secret (see below).
</details>

---

## Common problems

| Symptom | Cause | Fix |
|---|---|---|
| No services in Kibana, agent logs `Failed to export … localhost:4318` | Endpoint left at its default | `OTEL_EXPORTER_OTLP_ENDPOINT: http://apm-server:8200` |
| `Error opening zip file or JAR manifest missing`, container restarts | The jar isn't in `initial/otel/`, has another name, or the volume is missing | `ls -lh otel/`; the path in `-javaagent:` is the one inside the container |
| Same error, but the jar is there | Only a few KB: curl saved GitHub's redirect page | Download again with `-L` |
| Only one or two services in Kibana | The block was only added to some services | Copy the volume and the variables into all three |
| Only one service called `unknown_service:java` | `OTEL_SERVICE_NAME` missing | The agent would use `spring.application.name`; set the name explicitly anyway |
| Services appear after a minute only | Normal: export batches, APM Server set-up | Wait, reload |

---

## For the moderator

- Bad Wi-Fi? Have a copy of the jar on a USB stick, or ask people to download it before the workshop.
- The endpoint is *the* classic mistake. Ask "what's localhost inside a container?" instead of giving the answer.
- Step 5 is the detective task: don't give the answer away, the next slides debrief it.
  The cause, for you: `upper(sku) = upper(?)` in `StockMovementRepository` prevents the index
  from being used, on five million rows.
- Fast finishers: set `OTEL_SDK_DISABLED: "true"`, `docker compose up -d`, watch the data stop, switch it back.
  Or remove `OTEL_SERVICE_NAME`: the agent picks up `spring.application.name`.
- Next: hands-on 2.2 on branch `solution/2.2-switches-traceparent`.
