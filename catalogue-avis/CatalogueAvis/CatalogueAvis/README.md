# Catalogue (CatalogueAvis) - port 8081

Produits, catégories, images, stock. Base `catalogue_db`. Le nom Eureka et le context path
`/CatalogueAvis` sont conservés pour ne pas casser le Panier et le frontend.

Swagger : http://localhost:8081/CatalogueAvis/swagger-ui/index.html

Avis et commentaires : voir `../../AvisService`.

| Type | Communication |
|---|---|
| S2 synchrone | `GET /produit/detail/{id}` appelle Avis (Feign) |
| A1 asynchrone | publie `product.deleted` sur `catalogue.exchange` |
| A2 asynchrone | consomme `catalogue.review-changed.queue` |
