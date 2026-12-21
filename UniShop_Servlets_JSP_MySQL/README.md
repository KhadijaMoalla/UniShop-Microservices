# UniShop – Client web JSP / Servlets

Ce module est le **client web** de l'architecture microservices UniShop (Évaluation 4).
Les pages catalogue, recherche, détail produit et commande appellent l'**API Gateway** (`http://localhost:8086`) via `ProductApiClient` et `OrderApiClient`.

## Prérequis

- Les microservices `product-service` (8083), `order-service` (8084), `customer-service` (8085) et `gateway-service` (8086) doivent être démarrés.
- JDK 17+, Maven 3.9+, Tomcat 11.x.
- La Gateway est configurable avec `-Dunishop.gateway.url=...` ou la variable d'environnement `UNISHOP_GATEWAY_URL` (valeur par défaut : `http://localhost:8086`).

## Construire et déployer

```bash
mvn clean package
```

Copier `target/UniShop.war` dans `TOMCAT_HOME/webapps`, démarrer Tomcat puis ouvrir :

- `http://localhost:8080/UniShop/produits` (adapter le port à celui de `server.xml`, par exemple `8081`).

## URL de l'application

- `/produits` : catalogue
- `/recherche?q=portable` : recherche
- `/produit?id=1` : détail d'un produit
- `/commande?id=1` : formulaire de commande
- `POST /commande` : soumission de la commande

## Remarque sur les anciens servlets

Le module conserve des classes de l'Évaluation 2 (`dao/`, `service/`, `util/DBUtil`, `api/*ApiServlet`, `swagger-ui.html`) qui accèdent directement à la base `unishop_db`. Ils ne sont pas utilisés par les pages principales.
Pour les utiliser, copier `src/main/resources/db.properties.example` en `db.properties` et adapter les identifiants MySQL.
