# panier-commande-service (Backend)

Microservice **Panier & Commande** - Spring Boot 3.3 / Java 17 / MySQL.

## Prerequis
- JDK 17, Maven 3.9+
- MySQL 8 (la base `panier_commande_db` est creee automatiquement)

## Configuration
`src/main/resources/application.yml` : adapter `username` / `password` MySQL
et `produit.service.url` (URL du microservice Produit ou de la gateway).

## Lancement
```bash
# Avec le vrai microservice Produit
mvn spring-boot:run

# Sans le microservice Produit (produits simules, ids 1 a 5)
mvn spring-boot:run -Dspring-boot.run.profiles=standalone
```
Le service ecoute sur http://localhost:8082

## Endpoints
| Methode | URL | Description |
|---|---|---|
| GET | /api/panier/{userId} | Voir le panier |
| POST | /api/panier/{userId}/lignes | Ajouter {produitId, quantite} |
| PUT | /api/panier/{userId}/lignes/{ligneId} | Modifier la quantite {quantite} |
| PATCH | /api/panier/{userId}/coupon | Appliquer ou retirer un coupon {codeCoupon} |
| DELETE | /api/panier/{userId}/lignes/{ligneId} | Supprimer une ligne |
| DELETE | /api/panier/{userId} | Vider le panier |
| POST | /api/commandes/user/{userId} | Passer la commande {adresse: {rue, ville, codePostal, telephone}, remise} |
| GET | /api/commandes/user/{userId} | Historique des commandes |
| GET | /api/commandes | Toutes les commandes (admin) |
| GET | /api/commandes/{id} | Detail d'une commande |
| PATCH | /api/commandes/{id}/statut?statut=EXPEDIEE | Changer le statut (admin) |
| PATCH | /api/commandes/{id}/annuler | Annuler une commande |

## Test rapide
```bash
curl -X POST http://localhost:8082/api/panier/1/lignes -H "Content-Type: application/json" -d '{"produitId":1,"quantite":2}'
curl -X PATCH http://localhost:8082/api/panier/1/coupon -H "Content-Type: application/json" -d '{"codeCoupon":"PROMO10"}'
curl http://localhost:8082/api/panier/1
curl -X POST http://localhost:8082/api/commandes/user/1 -H "Content-Type: application/json" -d '{"adresse":{"rue":"12 rue de la Liberte","ville":"Tunis","codePostal":"1000","telephone":"20123456"},"remise":5.0}'
```
