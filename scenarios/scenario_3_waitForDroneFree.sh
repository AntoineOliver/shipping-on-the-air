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

echo "✅ Base créée"
sleep 1

# ----------------------------
# 2. CREATE DRONE
# ----------------------------
echo "👉 Creating drone..."


sleep 1

DRONE_RESPONSE=$(curl -s -X POST "$BASE_URL:$DRONE_PORT/drones/drone?baseId=BASE_DEFENSE")
echo $DRONE_RESPONSE | jq

echo "✅ Drone créé"


# ----------------------------
# 3. REGISTER USER
# ----------------------------
echo "👉 Register user..."

USER_RESPONSE=$(curl -s -X POST "$BASE_URL:$USER_PORT/users/register?name=Antoine&email=antoine@test.com&password=AnTOIne1234")
echo $USER_RESPONSE | jq

USER_ID=$(echo $USER_RESPONSE | jq -r '.id')

echo "✅ User créé: $USER_ID"
sleep 1

echo "👉 Register user..."

USER2_RESPONSE=$(curl -s -X POST "$BASE_URL:$USER_PORT/users/register?name=toto&email=antoine2@test.com&password=AnTOIne234")
echo $USER2_RESPONSE | jq

USER2_ID=$(echo $USER2_RESPONSE | jq -r '.id')

echo "✅ User créé: $USER2_ID"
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

DELIVERY2_RESPONSE=$(curl -s -X POST "$BASE_URL:$DELIVERY_PORT/deliveries" \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": \"$USER2_ID\",
    \"pickupLocationLat\": 48.8566,
    \"pickupLocationLon\": 2.3522,
    \"dropoffLocationLat\": 48.8647,
    \"dropoffLocationLon\": 2.3490,
    \"weight\": 2.1,
    \"requestedTimeStart\": \"2026-01-14T14:00:00Z\",
    \"requestedTimeEnd\": \"2026-01-14T16:00:00Z\"
}")

echo "Delivery ID: $DELIVERY2_RESPONSE"

DELIVERY2_ID=$DELIVERY2_RESPONSE
sleep 2

# ----------------------------
# 5. START DELIVERY
# ----------------------------
echo "👉 Starting delivery..."

curl -s -X POST "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/start"

echo "✅ Delivery started"
sleep 1

echo "👉 Starting delivery..."

curl -s -X POST "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY2_ID/start"

echo "✅ Delivery started"
sleep 5

# ----------------------------
# 6. START Payment
# ----------------------------

echo "👉 Starting payment..."

curl -s -X POST "$BASE_URL:$PAYMENT_PORT/payments/$USER_ID$UNDERSCORE$DELIVERY_ID/start"

echo "✅ Payment started"
sleep 5

curl -s -X POST "$BASE_URL:$PAYMENT_PORT/payments/$USER2_ID$UNDERSCORE$DELIVERY2_ID/start"

echo "✅ Payment started"
sleep 5


echo "✅ Payment 1"
curl -s "$BASE_URL:$PAYMENT_PORT/payments/$USER_ID$UNDERSCORE$DELIVERY_ID"

sleep 1

echo "✅ Payment 2"
curl -s "$BASE_URL:$PAYMENT_PORT/payments/$USER2_ID$UNDERSCORE$DELIVERY2_ID"


# ----------------------------
# 7. FOLLOW DELIVERY
# ----------------------------

echo "📡 START MONITORING (2,5 minutes )"

END=$((SECONDS+210))

while [ $SECONDS -lt $END ]; do

  echo "------------------------------------"

  echo "📦 DELIVERY STATUS"
  curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/status" | jq

  echo "⏱ REMAINING TIME"
  curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY_ID/remaining-time" | jq

  echo "🚁 DRONE STATE"
  curl -s "$BASE_URL:$DRONE_PORT/drones/drone?droneId=D-00001" | jq

  echo "📦 DELIVERY2 STATUS"
  curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY2_ID/status" | jq

  echo "⏱ REMAINING TIME"
  curl -s "$BASE_URL:$DELIVERY_PORT/deliveries/$DELIVERY2_ID/remaining-time" | jq


  echo "------------------------------------"
  echo ""

  sleep 5
done

echo "🎯 MONITORING DONE"