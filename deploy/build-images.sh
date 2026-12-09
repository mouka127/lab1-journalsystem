#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

docker build -t journal/user-service:1.0 services/user-service
docker build -t journal/clinical-service:1.0 services/clinical-service
docker build -t journal/message-service:1.0 services/message-service
docker build -t journal/image-service:1.1 image-service
docker build -t journal/search-service:1.0 search-service
docker build -t journal/gateway:1.0 gateway
docker build -t journal/frontend:1.0 frontend

CLUSTER=journal
if command -v kind >/dev/null 2>&1 && kind get clusters 2>/dev/null | grep -qx "$CLUSTER"; then
  kind load docker-image \
    journal/user-service:1.0 \
    journal/clinical-service:1.0 \
    journal/message-service:1.0 \
    journal/image-service:1.1 \
    journal/search-service:1.0 \
    journal/gateway:1.0 \
    journal/frontend:1.0 \
    --name "$CLUSTER"
  if kubectl --context "kind-$CLUSTER" -n journal get deploy >/dev/null 2>&1; then
    kubectl --context "kind-$CLUSTER" -n journal rollout restart deployment
  fi
fi

echo "Bilder klara."
echo "Appen körs på http://localhost:30080 när klustret är igång."
