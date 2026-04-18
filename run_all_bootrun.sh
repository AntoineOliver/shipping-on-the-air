#!/bin/bash
# run_all_bootrun.sh ; exec bash

echo "🚀"

# Delivery
wt.exe bash -c "./gradlew bootRunDelivery --no-daemon --no-build-cache --args='--server.port=8080'"

# User
wt.exe bash -c "./gradlew bootRunUser --no-daemon --no-build-cache --args='--server.port=8081'"

# Dronefleet
wt.exe bash -c "./gradlew bootRunDronefleet --no-daemon --no-build-cache --args='--server.port=8082'"

# Payment
wt.exe bash -c "./gradlew bootRunPayment --no-daemon --no-build-cache --args='--server.port=8083'"

# Notification
wt.exe bash -c "./gradlew bootRunNotification --no-daemon --no-build-cache --args='--server.port=8084'"

echo "Every services are running."