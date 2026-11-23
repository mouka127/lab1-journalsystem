# Journalsystem — mikrotjänster

Labben tar journalen från lab 1 och delar den i egna tjänster. Varje tjänst har sin egen data. Frontend och gateway är de enda delarna webbläsaren pratar med.

## Tjänster

| Tjänst | Teknik | Ansvar | Data |
| --- | --- | --- | --- |
| user-service | Spring Boot | Konto, inloggning, patienter, vårdpersonal | `userdb` |
| clinical-service | Spring Boot | Vårdkontakter, observationer, diagnoser | `clinicaldb` |
| message-service | Spring Boot | Meddelandetrådar | `messagedb` |
| image-service | Node.js | Spara och hämta bilder. Läkare ritar och lägger in text, tjänsten bränner in det i bildfilen | filer på disk |
| search-service | Quarkus, reaktiv | Sök patienter på namn, diagnos, personnummer, e-post, plats och fritext. Sök via läkare: vilka patienter de har, och vilka besök de haft en dag | ingen egen databas, anropar de andra tjänsterna med Mutiny |

`GET /api/patients/{id}` ligger kvar i user-service och hämtar diagnoser och besök från clinical-service, så journalvyn fungerar som tidigare.

## Köra i Kubernetes

Bygg bilderna i samma Docker som klustret använder.

```bash
chmod +x deploy/build-images.sh
# minikube:
eval $(minikube docker-env)
./deploy/build-images.sh
kubectl apply -k k8s/overlays/local
minikube service frontend -n journal
```

```bash
# kind:
KIND_CLUSTER=kind ./deploy/build-images.sh
kubectl apply -k k8s/overlays/local
```

Lokalt overlay sätter frontend till NodePort `30080`.

På cbhcloud: tagga och pusha bilderna till kursens registry, byt `image` i `k8s/services.yaml` och sätt `imagePullPolicy: Always`. Sätt host i `k8s/ingress.yaml` till den adress ni fått och kör:

```bash
kubectl apply -k k8s
```

Ingress-klassen är `nginx`. Byt `ingressClassName` om klustret använder en annan.

MySQL skapar `userdb`, `clinicaldb` och `messagedb`. Användare och lösenord för labben är `journal` / `journal`.

## Docker Compose

```bash
docker compose up --build
```

Gränssnittet ligger på `http://localhost:3000` och API-gateway på `http://localhost:8080`.

Utan Docker kan Spring-tjänsterna startas med profilen `local` (H2 i minnet) på portarna 8081, 8082 och 8083. image-service tar `PORT=8084`, search-service `QUARKUS_HTTP_PORT=8085`, och `node scripts/dev-gateway.mjs` samlar dem på port 8080. Kubernetes och Compose använder MySQL.

## Sök och bilder

- `GET /api/search/patients?name=&condition=&personalNumber=&email=&location=&q=`
- `GET /api/search/practitioners?name=`
- `GET /api/search/practitioners/{id}/patients`
- `GET /api/search/practitioners/{id}/encounters?date=2026-11-23`
- `POST /api/images` med fil, `patientId` och `practitionerId`
- `POST /api/images/{id}/annotate` med `strokes`, `texts` och `practitionerId`

Bara läkare och personal får ladda upp och rita. Patienter kan se sina bilder.
