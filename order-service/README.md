# Order Service

Service **orchestrateur** du système. C'est le point d'entrée unique pour les clients : il reçoit les commandes globales, les découpe par commerçant, publie les événements Kafka et suit l'état global jusqu'à la complétion.

## Responsabilités

1. **Recevoir** une commande globale via `POST /orders`
2. **Découper** la commande en sous-commandes, une par commerçant impliqué
3. **Publier** un événement `merchant-order-created` pour chaque sous-commande
4. **Écouter** les événements `merchant-order-processed` retournés par les commerçants
5. **Recalculer** et mettre à jour le statut global de la commande

## API

### POST /orders — Créer une commande

**Corps de la requête :**
```json
{
  "items": [
    { "merchantId": "merchant-1", "productId": "p1", "quantity": 2 },
    { "merchantId": "merchant-2", "productId": "p2", "quantity": 1 }
  ]
}
```

**Réponse 201 Created :**
```json
{
  "id": "uuid",
  "status": "PENDING",
  "createdAt": "...",
  "updatedAt": "...",
  "subOrders": [
    { "id": "uuid", "merchantId": "merchant-1", "status": "PENDING" },
    { "id": "uuid", "merchantId": "merchant-2", "status": "PENDING" }
  ]
}
```

### GET /orders/{id} — Consulter une commande

Retourne l'état courant de la commande et de ses sous-commandes.

## Machine à états

```
           PENDING
          /       \
    (tous OK)   (tous KO)
        |             |
   COMPLETED       FAILED

    (mix OK/KO)
         |
  PARTIALLY_COMPLETED
```

L'état est recalculé à chaque fois qu'une réponse de commerçant arrive.

## Structure du code

```
src/main/java/com/example/orderservice/
├── api/                        # Couche HTTP
│   ├── OrderController.java    # Endpoints REST
│   └── dto/                    # Objets de requête/réponse
├── domain/                     # Couche données
│   ├── GlobalOrder.java        # Commande globale (entité JPA)
│   ├── SubOrder.java           # Sous-commande par commerçant (entité JPA)
│   ├── GlobalOrderStatus.java  # Enum: PENDING, COMPLETED, PARTIALLY_COMPLETED, FAILED
│   ├── SubOrderStatus.java     # Enum: PENDING, SUCCESS, FAILED
│   ├── GlobalOrderRepository.java
│   └── SubOrderRepository.java
├── events/                     # Couche Kafka
│   ├── dto/                    # Structures des événements
│   ├── OrderEventProducer.java           # Publie merchant-order-created
│   └── MerchantOrderProcessedConsumer.java  # Consomme merchant-order-processed
├── service/
│   ├── OrderService.java               # Logique métier principale
│   └── GlobalOrderStateCalculator.java # Calcule le statut global (pure, sans Spring)
└── config/
    └── KafkaConfig.java        # ObjectMapper (JavaTimeModule) + ack MANUAL_IMMEDIATE
```

## Configuration

| Propriété | Valeur |
|---|---|
| Port | 8080 |
| Base de données | H2 in-memory (`jdbc:h2:mem:orderdb`) |
| Console H2 | http://localhost:8080/h2-console |
| Consumer group Kafka | `order-service-group` |
| Topic consommé | `merchant-order-processed` |
| Topic produit | `merchant-order-created` |

## Lancement

```bash
mvn spring-boot:run
```
