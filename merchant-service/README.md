# Merchant Service

Service **commerçant autonome**. Il représente un commerçant indépendant qui traite ses propres sous-commandes. Le même code tourne en deux instances (merchant-1 et merchant-2) pour simuler plusieurs commerçants indépendants.

## Responsabilités

1. **Écouter** les événements `merchant-order-created` sur Kafka
2. **Filtrer** : ne traiter que les événements destinés à son propre `merchantId`
3. **Vérifier l'idempotence** : ignorer un événement déjà traité (via `eventId` unique)
4. **Traiter** la sous-commande (simulation avec probabilité d'échec configurable)
5. **Publier** un événement `merchant-order-processed` avec le résultat (SUCCESS ou FAILED)

## Pourquoi deux instances ?

Chaque instance est configurée avec un `merchantId` différent via un profil Spring. Elles partagent le même code mais sont totalement indépendantes : consumer group Kafka distinct, base de données H2 distincte.

```
merchant-service (merchant1 profile)  →  merchantId=merchant-1, port=8081, group=merchant-1-group
merchant-service (merchant2 profile)  →  merchantId=merchant-2, port=8082, group=merchant-2-group
```

## Idempotence

Chaque événement Kafka contient un `eventId` (UUID). Avant de traiter, le service vérifie en base si cet `eventId` a déjà été traité. Si oui, il ignore silencieusement.

En cas de race condition (deux threads passant le check simultanément), la contrainte `UNIQUE` sur la colonne `processed_event_id` en base de données joue le rôle de garde ultime.

## Simulation d'échecs

Le traitement est simulé avec une probabilité d'échec configurable par instance :

| Instance | Probabilité d'échec |
|---|---|
| merchant-1 | 20% |
| merchant-2 | 40% |

Cela permet de tester les cas `COMPLETED`, `PARTIALLY_COMPLETED` et `FAILED` dans l'orchestrateur.

## Structure du code

```
src/main/java/com/example/merchantservice/
├── domain/
│   ├── MerchantOrder.java          # Entité JPA (contrainte UNIQUE sur processed_event_id)
│   ├── MerchantOrderStatus.java    # Enum: PENDING, SUCCESS, FAILED
│   └── MerchantOrderRepository.java
├── events/
│   ├── dto/                        # Structures des événements Kafka
│   ├── MerchantOrderCreatedConsumer.java   # Consomme merchant-order-created
│   └── MerchantOrderProcessedProducer.java # Publie merchant-order-processed
├── service/
│   └── MerchantOrderService.java   # Logique : simulation succès/échec + persistance
└── config/
    └── KafkaConfig.java            # ObjectMapper (JavaTimeModule) + ack MANUAL_IMMEDIATE
```

## Configuration

| Propriété | merchant-1 | merchant-2 |
|---|---|---|
| Port | 8081 | 8082 |
| `merchant.id` | `merchant-1` | `merchant-2` |
| Consumer group | `merchant-1-group` | `merchant-2-group` |
| Probabilité d'échec | 20% | 40% |
| Base de données | H2 in-memory (`merchantdb-merchant-1`) | H2 in-memory (`merchantdb-merchant-2`) |
| Topic consommé | `merchant-order-created` | `merchant-order-created` |
| Topic produit | `merchant-order-processed` | `merchant-order-processed` |

## Lancement

```bash
# Instance merchant-1
mvn spring-boot:run -Dspring-boot.run.profiles=merchant1

# Instance merchant-2 (autre terminal)
mvn spring-boot:run -Dspring-boot.run.profiles=merchant2
```
