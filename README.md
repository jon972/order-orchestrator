# Order Orchestrator

Système de démonstration d'une architecture **event-driven distribuée** : un client passe une commande globale contenant des produits de plusieurs commerçants, et le système orchestre le traitement de façon asynchrone via Kafka.

## Concept

```
Client
  │
  ▼
POST /orders
  │
  ▼
order-service (orchestrateur)
  │  ── publie ──▶  [Kafka: merchant-order-created]
  │                         │
  │               ┌─────────┴─────────┐
  │               ▼                   ▼
  │       merchant-service       merchant-service
  │        (merchant-1)           (merchant-2)
  │               │                   │
  │  ◀── publie ──┴─────────┬─────────┘
  │              [Kafka: merchant-order-processed]
  │
  ▼
Mise à jour de l'état global (COMPLETED / PARTIALLY_COMPLETED / FAILED)
```

## Services

| Service | Rôle | Port |
|---|---|---|
| `order-service` | Crée les commandes, orchestre, suit l'état global | 8080 |
| `merchant-service` (instance 1) | Traite les sous-commandes du merchant-1 | 8081 |
| `merchant-service` (instance 2) | Traite les sous-commandes du merchant-2 | 8082 |

## Prérequis

- Java 21
- Maven 3.8+
- Docker Desktop (pour Kafka)

## Démarrage

```bash
# 1. Lancer Kafka + Zookeeper
docker compose up -d

# Attendre ~15 secondes que les topics soient créés, puis :

# 2. Lancer order-service (terminal 1)
cd order-service
mvn spring-boot:run

# 3. Lancer merchant-service instance 1 (terminal 2)
cd merchant-service
mvn spring-boot:run -Dspring-boot.run.profiles=merchant1

# 4. Lancer merchant-service instance 2 (terminal 3)
cd merchant-service
mvn spring-boot:run -Dspring-boot.run.profiles=merchant2
```

## Utilisation

### Créer une commande

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{
    "items": [
      { "merchantId": "merchant-1", "productId": "p1", "quantity": 2 },
      { "merchantId": "merchant-2", "productId": "p2", "quantity": 1 }
    ]
  }'
```

Réponse :
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PENDING",
  "subOrders": [
    { "id": "...", "merchantId": "merchant-1", "status": "PENDING" },
    { "id": "...", "merchantId": "merchant-2", "status": "PENDING" }
  ]
}
```

### Consulter l'état d'une commande

```bash
curl http://localhost:8080/orders/{id}
```

Après ~1-2 secondes, le statut sera mis à jour :

| Statut | Signification |
|---|---|
| `PENDING` | En attente de réponse d'au moins un commerçant |
| `COMPLETED` | Tous les commerçants ont traité avec succès |
| `PARTIALLY_COMPLETED` | Certains ont réussi, d'autres ont échoué |
| `FAILED` | Tous les commerçants ont échoué |

## Topics Kafka

| Topic | Producteur | Consommateur |
|---|---|---|
| `merchant-order-created` | order-service | merchant-service |
| `merchant-order-processed` | merchant-service | order-service |

## Concepts illustrés

- **Architecture event-driven** : les services communiquent uniquement via Kafka, sans appels HTTP directs
- **Cohérence éventuelle** : l'état global se construit au fur et à mesure des réponses
- **Idempotence** : chaque événement est identifié par un `eventId` unique — un doublon est détecté et ignoré
- **Échecs partiels** : si un commerçant échoue, les autres continuent ; l'état global reflète la réalité
- **Autonomie des services** : chaque service a sa propre base de données (H2 in-memory)
