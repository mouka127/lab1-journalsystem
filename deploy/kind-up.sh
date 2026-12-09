#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

if ! command -v kind >/dev/null 2>&1; then
  echo "kind saknas. Kör: brew install kind"
  exit 1
fi

if ! kind get clusters | grep -qx journal; then
  kind create cluster --name journal --config k8s/kind.yaml
fi

kubectl config use-context kind-journal
./deploy/build-images.sh
kubectl apply -k k8s/overlays/local
kubectl -n journal rollout status deployment --timeout=300s
echo "Appen: http://localhost:30080"
