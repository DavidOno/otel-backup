#!/bin/sh
# Simulates shoppers: places orders and looks them up again.
ORDER_URL=${ORDER_URL:-http://localhost:8080}
SKUS="KB-001 MS-002 MN-003 HP-004 CB-005 DS-006 KC-007"

pick_sku() {
  set -- $SKUS
  shift $((RANDOM % $#))
  echo "$1"
}

echo "Generating load against $ORDER_URL"
while true; do
  customer="customer-$((RANDOM % 50))"
  lines="{\"sku\":\"$(pick_sku)\",\"quantity\":$((RANDOM % 3 + 1))}"
  if [ $((RANDOM % 3)) -eq 0 ]; then
    lines="$lines,{\"sku\":\"$(pick_sku)\",\"quantity\":1}"
  fi

  response=$(curl -s -w '\n%{http_code}' -X POST "$ORDER_URL/orders" \
    -H 'Content-Type: application/json' \
    -d "{\"customerId\":\"$customer\",\"lines\":[$lines]}")
  status=$(echo "$response" | tail -n1)
  echo "POST /orders -> $status"

  order_id=$(echo "$response" | head -n1 | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')
  if [ -n "$order_id" ] && [ $((RANDOM % 2)) -eq 0 ]; then
    curl -s -o /dev/null "$ORDER_URL/orders/$order_id"
  fi
  if [ $((RANDOM % 10)) -eq 0 ]; then
    curl -s -o /dev/null "$ORDER_URL/orders?status=SHIPPED&limit=10"
  fi

  sleep "0.$((RANDOM % 5 + 3))"
done
