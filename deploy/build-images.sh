#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

docker build -t journal/user-service:1.0 services/user-service
docker build -t journal/clinical-service:1.0 services/clinical-service
docker build -t journal/message-service:1.0 services/message-service
docker build -t journal/image-service:1.0 image-service
docker build -t journal/search-service:1.0 search-service
docker build -t journal/gateway:1.0 gateway
docker build -t journal/frontend:1.0 frontend

if command -v kind >/dev/null 2>&1 && [ -n "${KIND_CLUSTER:-}" ]; then
  kind load docker-image \
    journal/user-service:1.0 \
    journal/clinical-service:1.0 \
    journal/message-service:1.0 \
    journal/image-service:1.0 \
    journal/search-service:1.0 \
    journal/gateway:1.0 \
    journal/frontend:1.0 \
    --name "$KIND_CLUSTER"
fi

echo "Bilder klara. För minikube: eval \$(minikube docker-env) innan skriptet."
echo "Starta lokalt: kubectl apply -k k8s/overlays/local"
echo "På cbhcloud: byt image-namn till ert registry och imagePullPolicy till Always, lägg ingress-host, kör kubectl apply -k k8s"
