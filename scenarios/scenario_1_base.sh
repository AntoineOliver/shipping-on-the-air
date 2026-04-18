#!/bin/bash
set -e


BASE_URL="http://localhost"
DELIVERY_PORT="8080"
USER_PORT="8081"
DRONE_PORT="8082"
PAYMENT_PORT="8083"
UNDERSCORE="_"

echo "🚀 START SCENARIO"

# ----------------------------
# 1. CREATE BASE
# ----------------------------
echo "👉 Creating base..."

curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/base?name=DEFENSE&latitude=48.8924&longitude=2.2369&capacity=10" | jq

echo "✅ Base created"
sleep 1

# ----------------------------
# 2. CREATE DRONE
# ----------------------------
echo "👉 Creating drone..."

DRONE_RESPONSE=$(curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/drone?baseId=BASE_DEFENSE")
echo $DRONE_RESPONSE | jq

echo "✅ Drone created"
sleep 1

# ----------------------------
# 3. REGISTER USER
# ----------------------------
echo "👉 Register user..."

USER_RESPONSE=$(curl -s -X POST "$BASE_URL:$USER_PORT/users/register?name=Antoine&email=antoine@test.com&password=AnTOIne1234")
echo $USER_RESPONSE | jq

USER_ID=$(echo $USER_RESPONSE | jq -r '.id')

echo "✅ User crated: $USER_ID"
sleep 1

# ----------------------------
# 4. CREATE DELIVERY
# ----------------------------
echo "👉 Creating delivery..."

DELIVERY_RESPONSE=$(curl -s -X POST "$BASE_URL:$DELIVERY_PORT/deliveries" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": \"$USER_ID\",
    \"pickupLocationLat\": 48.8566,
    \"pickupLocationLon\": 2.3522,
    \"dropoffLocationLat\": 48.8647,
    \"dropoffLocationLon\": 2.3490,
    \"weight\": 2.1,
    \"requestedTimeStart\": \"2026-01-14T14:00:00Z\",
    \"requestedTimeEnd\": \"2026-01-14T16:00:00Z\"
}")

echo "Delivery ID: $DELIVERY_RESPONSE"

DELIVERY_ID=$DELIVERY_RESPONSE
sleep 2

# ----------------------------
# 5. START DELIVERY
# ----------------------------
echo "👉 Starting delivery..."

curl -s -X POST "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/start"

echo "✅ Delivery started"
sleep 5


# ----------------------------
# 5. START DELIVERY
# ----------------------------

echo "👉 Starting payment..."

curl -s -X POST "$BASE_URL:$PAYMENT_PORT/payments/$USER_ID$UNDERSCORE$DELIVERY_ID/start"

echo "✅ Payment started"

sleep 2

echo "✅ Payment 1 :    "
PAYMENT_STATUS=$(curl -s "$BASE_URL:$PAYMENT_PORT/payments/$USER_ID$UNDERSCORE$DELIVERY_ID" | tr -d '"')

echo "$PAYMENT_STATUS"

if [ "$PAYMENT_STATUS" = "PAYMENT_FAILED" ]; then
  echo "❌ Payment refused → scenario ended, delivery FAILED"
  exit 1
fi

sleep 5


# ----------------------------
# 5. START DELIVERY
# ----------------------------

echo "📡 START MONITORING (2 minutes)"

END=$((SECONDS+120))

while [ $SECONDS -lt $END ]; do

  echo "------------------------------------"

  echo "📦 DELIVERY STATUS"
  DELIVERY_JSON=$(curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/status")
  echo "$DELIVERY_JSON" | jq

  DELIVERY_STATUS=$(echo "$DELIVERY_JSON" | jq -r '.status')

  echo "⏱ REMAINING TIME"
  curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/remaining-time" | jq

  echo "🚁 DRONE STATE"
  curl -s "$BASE_URL:$DRONE_PORT/drones/drone?droneId=D-00001" | jq

  echo "------------------------------------"
  echo ""

  if [ "$DELIVERY_STATUS" = "COMPLETED" ]; then
    echo "✅ Livraison terminée → fin du scénario"
    exit 0
  fi

  sleep 5
done

echo "🎯 MONITORING DONE"