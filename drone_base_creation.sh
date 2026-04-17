#!/bin/bash
set -e

BASE_URL="http://localhost"
DELIVERY_PORT="8080"
USER_PORT="8081"
DRONE_PORT="8082"
PAYMENT_PORT="8083"
UNDERSCORE="_"

echo "🚀"

# ----------------------------
# 1. CREATE BASE
# ----------------------------
echo "👉 Creating bases..."

curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/base?name=DEFENSE&latitude=48.8924&longitude=2.2369&capacity=10" | jq
curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/base?name=CHATELET&latitude=48.8589&longitude=2.3470&capacity=10" | jq
curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/base?name=BERCY&latitude=48.8400&longitude=2.2870&capacity=10" | jq

echo "✅ Bases created BERCY DEFENSE CHATELET"
sleep 1

for i in {1..10}; do
  echo "Iteration $i"
  echo "------------------------------------"

  DRONE_RESPONSE=$(curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/drone?baseId=BASE_DEFENSE")
  echo $DRONE_RESPONSE | jq

  DRONE_RESPONSE2=$(curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/drone?baseId=BASE_BERCY")
  echo $DRONE_RESPONSE2 | jq

  DRONE_RESPONSE3=$(curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/drone?baseId=BASE_CHATELET")
  echo $DRONE_RESPONSE3 | jq

  echo "------------------------------------"

  sleep 1
done
