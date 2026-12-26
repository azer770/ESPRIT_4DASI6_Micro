# MS6 — Microservice Messagerie (tn.esprit:messagerie-service)

## Prérequis
- Java 17+, Maven 3.9+
- MySQL 8+ (base `messagerie_db`)
- RabbitMQ 3.12+ (port 5672)
- Eureka Server (port 8761)

## Démarrage rapide
1. Exécuter `sql/schema.sql` sur MySQL.
2. Définir les variables d'environnement :
   ```bash
   export MYSQL_USER=root
   export MYSQL_PASSWORD=votre_mot_de_passe
   export JWT_SECRET=votre_cle_secrete_jwt_au_moins_32_caracteres
   ```
3. Lancer le microservice :
   ```bash
   mvn spring-boot:run
   ```
4. Vérifier l'enregistrement sur Eureka : `http://localhost:8761` → `MESSAGERIE-SERVICE`.

## Endpoints REST (Port 8086)
- `POST /api/conversations` — Créer une conversation (PRODUCT ou SUPPORT)
- `GET /api/conversations` — Lister mes conversations
- `GET /api/conversations/{id}` — Détails d'une conversation (403 si non-participant)
- `POST /api/conversations/{id}/participants` — Ajouter un participant
- `PUT /api/conversations/{id}/deactivate` — Désactiver une conversation
- `POST /api/conversations/{id}/messages` — Envoyer un message (senderId extrait du JWT)
- `GET /api/conversations/{id}/messages` — Historique paginé
- `PUT /api/messages/{id}/read` — Marquer un message comme lu

## Contrat RabbitMQ (MS5 → MS6)
- **Exchange**: `support.exchange` (Topic)
- **Routing key**: `ticket.created`
- **Queue**: `messagerie.ticket.created.queue` (avec DLQ `messagerie.ticket.created.dlq`)
- **Payload**: `{ "eventId": "evt-123", "ticketId": 15, "userId": 10, "agentId": 5 }`
