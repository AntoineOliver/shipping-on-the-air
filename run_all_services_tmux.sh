#!/bin/bash

SESSION="microservices"

echo "🚀 Démarrage des microservices dans tmux..."

# Créer une nouvelle session détachée
tmux new-session -d -s $SESSION

# Fenêtre Delivery
tmux rename-window -t $SESSION "Delivery"
tmux send-keys -t $SESSION "./gradlew bootRunDelivery --no-daemon --no-build-cache --args='--server.port=8080'" C-m

# Fenêtre User
tmux new-window -t $SESSION -n "User"
tmux send-keys -t $SESSION:1 "./gradlew bootRunUser --no-daemon --no-build-cache --args='--server.port=8081'" C-m

# Fenêtre Dronefleet
tmux new-window -t $SESSION -n "Dronefleet"
tmux send-keys -t $SESSION:2 "./gradlew bootRunDronefleet --no-daemon --no-build-cache --args='--server.port=8082'" C-m

# Fenêtre Payment
tmux new-window -t $SESSION -n "Payment"
tmux send-keys -t $SESSION:3 "./gradlew bootRunPayment --no-daemon --no-build-cache --args='--server.port=8083'" C-m

# Attacher la session
tmux attach -t $SESSION