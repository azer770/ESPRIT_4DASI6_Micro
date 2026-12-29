# AvisService - port 8084

Avis et commentaires. Base `avis_db`. Le port 8082 est déjà pris par le Panier.

Swagger : http://localhost:8084/AvisService/swagger-ui/index.html

| Type | Communication |
|---|---|
| S1 synchrone | vérifie le produit dans le Catalogue avant d'ajouter un avis ou un commentaire |
| A1 asynchrone | consomme `avis.product-deleted.queue` |
| A2 asynchrone | publie `review.changed` sur `avis.exchange` |

## Lancer (depuis la racine du projet)
    docker compose up -d mongodb rabbitmq keycloak eureka
Puis lancer `CatalogueServiceApplication` et `AvisServiceApplication` (profil `dev` pour tester sans token).

## Récupérer les anciennes données (une seule fois)
    docker compose cp catalogue-avis/migration-mongo.js mongodb:/tmp/m.js
    docker compose exec mongodb mongosh -u admin -p admin123 --authenticationDatabase admin /tmp/m.js
