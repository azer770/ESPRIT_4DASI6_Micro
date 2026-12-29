# Catalogue (`catalogue-service`)

Le service gère les produits, les catégories, les images et le stock dans `catalogue_db`.
Docker Compose et Eureka l'identifient par `catalogue-service`. Son adresse interne est
`http://catalogue-service:8081/CatalogueService`.

Depuis la racine du projet, la passerelle expose [Swagger](http://localhost:8888/CatalogueService/swagger-ui/index.html)
et les routes sous `/CatalogueService`. Elle accepte aussi l'ancien préfixe `/CatalogueAvis`.

Les avis et commentaires sont gérés par [AvisService](../AvisService/README.md).

| Type | Communication |
|---|---|
| S2 synchrone | `GET /produit/detail/{id}` appelle Avis (Feign) |
| A1 asynchrone | publie `product.deleted` sur `catalogue.exchange` |
| A2 asynchrone | consomme `catalogue.review-changed.queue` |
