#!/bin/sh
# One-off Kibana setup for the workshop: creates the data views for Discover, so nobody has to click
# through Stack Management. Runs once after Kibana is healthy, then exits. Safe to run again (override).
# allowNoIndex: on main nothing sends data yet, so the patterns don't match anything at first.
set -eu

KIBANA_URL="${KIBANA_URL:-http://kibana:5601}"

data_view() {
  id="$1"; pattern="$2"; name="$3"
  for attempt in 1 2 3 4 5 6 7 8 9 10; do
    if curl -fsS -X POST "$KIBANA_URL/api/data_views/data_view" \
         -H 'kbn-xsrf: true' -H 'Content-Type: application/json' \
         -d "{\"override\":true,\"data_view\":{\"id\":\"$id\",\"title\":\"$pattern\",\"name\":\"$name\",\"timeFieldName\":\"@timestamp\",\"allowNoIndex\":true}}" \
         > /dev/null; then
      echo "Data view '$name' ($pattern) ready"
      return 0
    fi
    echo "Kibana not ready for data views yet (attempt $attempt), retrying in 5s"
    sleep 5
  done
  echo "Could not create data view '$name'" >&2
  return 1
}

# Application logs: the APM Server writes them to logs-apm.app.<service>-default.
data_view workshop-logs   'logs-*'   'Logs (all services)'
# Spans and transactions, for ad-hoc queries next to the APM UI.
data_view workshop-traces 'traces-*' 'Traces (all services)'

# Open Discover on the logs by default.
curl -fsS -X POST "$KIBANA_URL/api/data_views/default" \
  -H 'kbn-xsrf: true' -H 'Content-Type: application/json' \
  -d '{"data_view_id":"workshop-logs","force":true}' > /dev/null
echo "Default data view: Logs (all services)"
