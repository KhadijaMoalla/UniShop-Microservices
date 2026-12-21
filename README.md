# UniShop – Architecture Microservices (Évaluation 4)

Application e-commerce pédagogique **UniShop** décomposée en microservices Spring Boot, exposée à un client web Java (Jakarta Servlets / JSP) via une API Gateway.

> Dépôt de l'Évaluation 2 (version Servlets/JDBC + API REST sans Spring) : <https://github.com/KhadijaMoalla/UniShop-Evaluation-2>

## 1. Schéma architectural

```mermaid
flowchart LR
    U[Navigateur] --> T["Tomcat :8081<br/>UniShop - Servlets / JSP"]
    T -->|"HTTP / JSON"| G["gateway-service :8086<br/>Spring Cloud Gateway"]
    G -->|"/api/produits/**"| P["product-service :8083"]
    G -->|"/api/commandes/**"| O["order-service :8084"]
    G -->|"/api/clients/**"| C["customer-service :8085"]
    P --> DB1[("unishop_products")]
    O --> DB2[("unishop_orders")]
    C --> DB3[("unishop_customers")]
    O -->|"REST : GET /api/produits/{id}<br/>POST /{id}/reserver<br/>POST /{id}/liberer"| P
```

| Composant | Technologie | Port | Rôle | Base de données |
|---|---|---|---|---|
| `UniShop_Servlets_JSP_MySQL` | Jakarta Servlets, JSP/JSTL, Jackson, HTTP Client | Tomcat (8080 ou 8081) | Client web : catalogue, recherche, détail, commande | – (passe par la Gateway) |
| `gateway-service` | Spring Cloud Gateway | 8086 | Point d'entrée unique, routage vers les microservices | – |
| `product-service` | Spring Boot, Spring JDBC | 8083 | Produits et gestion du stock | `unishop_products` |
| `order-service` | Spring Boot, Spring JDBC, RestClient | 8084 | Commandes, calcul du montant, orchestration stock | `unishop_orders` |
| `customer-service` | Spring Boot, Spring JDBC | 8085 | Clients | `unishop_customers` |

Chaque microservice possède **sa propre base de données** : aucune requête SQL ne traverse les frontières des services.

## 2. Justification des choix

### Décomposition par domaine métier
- **produits** : catalogue et stock (domaine autonome réutilisable par le catalogue, la recherche et les commandes).
- **commandes** : cycle de vie d'une commande ; dépend du prix et du stock des produits.
- **clients** : référentiel des clients (CRUD REST).
- **gateway** : façade unique pour le client web, qui ne connaît ni les ports internes ni la topologie des services.

### Communication
- Échanges **synchrones REST/JSON** : simples à démontrer et nécessaires pour valider prix et stock en temps réel lors d'une commande.
- Le client web et les appels externes passent par la **Gateway (8086)**.
- `order-service` appelle directement `product-service` (`product.service.url`) pour :
  1. récupérer le produit et son prix réel,
  2. réserver le stock (`POST /api/produits/{id}/reserver`),
  3. **libérer le stock** (`POST /api/produits/{id}/liberer`) si l'enregistrement de la commande échoue (compensation).
- Erreurs normalisées par `@RestControllerAdvice` dans chaque service (`400` pour les données invalides, `500` pour une erreur base de données).

### Persistance
- Spring JDBC avec SQL explicite, `GeneratedKeyHolder` pour récupérer les identifiants auto-générés de façon fiable.
- Une base MySQL par service (`unishop_products`, `unishop_orders`, `unishop_customers`), créées par `database/init_microservices.sql`.

### Limites et perspectives
- Couplage synchrone `order-service → product-service` : si `product-service` est indisponible, la commande échoue (`503`).
- Une évolution possible serait d'introduire une file de messages (RabbitMQ/Kafka) pour une communication asynchrone, et d'ajouter une authentification (JWT).

## 3. Prérequis

- JDK 21
- Maven 3.9+
- MySQL 8.x
- Apache Tomcat 11.x (Jakarta Servlet 6.1)

## 4. Démarrage

### 4.1 Initialiser les bases

```sql
-- avec un compte administrateur MySQL (root)
SOURCE database/init_microservices.sql;
```

Le script crée les 3 bases, leurs tables, les produits de démonstration et l'utilisateur `unishop_user` (`khadija123` par défaut).

### 4.2 Construire et démarrer les microservices

```bash
mvn -B -f product-service/pom.xml clean package
mvn -B -f customer-service/pom.xml clean package
mvn -B -f order-service/pom.xml clean package
mvn -B -f gateway-service/pom.xml clean package

java -jar product-service/target/product-service-1.0-SNAPSHOT.jar
java -jar customer-service/target/customer-service-1.0-SNAPSHOT.jar
java -jar order-service/target/order-service-1.0-SNAPSHOT.jar
java -jar gateway-service/target/gateway-service-1.0.0.jar
```

Ordre conseillé : `product-service`, `customer-service`, `order-service`, puis `gateway-service`.
Les identifiants MySQL sont configurables via les variables d'environnement `DB_USERNAME` et `DB_PASSWORD` (valeurs par défaut : `unishop_user` / `khadija123`).

### 4.3 Construire et déployer le client web

```bash
mvn -B -f UniShop_Servlets_JSP_MySQL/pom.xml clean package
```

Copier `UniShop_Servlets_JSP_MySQL/target/UniShop.war` dans `TOMCAT_HOME/webapps`, démarrer Tomcat puis ouvrir :

- `http://localhost:8080/UniShop/produits` (ou le port configuré dans Tomcat, `8081` dans l'environnement de développement).
- L'URL de la Gateway est `http://localhost:8086` par défaut ; elle est modifiable avec `-Dunishop.gateway.url=...` ou la variable d'environnement `UNISHOP_GATEWAY_URL`.

## 5. API REST (via la Gateway `http://localhost:8086`)

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/api/produits` | Lister les produits |
| GET | `/api/produits/{id}` | Détail d'un produit |
| POST | `/api/produits` | Ajouter un produit |
| PUT | `/api/produits/{id}` | Modifier un produit |
| DELETE | `/api/produits/{id}` | Supprimer un produit |
| POST | `/api/produits/{id}/reserver?quantite=N` | Réserver N unités de stock |
| POST | `/api/produits/{id}/liberer?quantite=N` | Libérer N unités de stock |
| GET | `/api/commandes` | Lister les commandes |
| GET | `/api/commandes/{id}` | Détail d'une commande |
| POST | `/api/commandes` | Créer une commande (prix et stock résolus par `product-service`) |
| GET | `/api/clients` | Lister les clients |
| GET | `/api/clients/{id}` | Détail d'un client |
| POST | `/api/clients` | Ajouter un client |
| PUT | `/api/clients/{id}` | Modifier un client |
| DELETE | `/api/clients/{id}` | Supprimer un client |

## 6. Exemples de tests (curl)

```bash
# Catalogue
curl http://localhost:8086/api/produits

# Créer une commande
curl -X POST http://localhost:8086/api/commandes \
  -H "Content-Type: application/json" \
  -d '{"nomClient":"Ali Test","emailClient":"ali@test.tn","produitId":1,"quantite":2}'

# Vérifier la baisse du stock (stock initial - 2)
curl http://localhost:8086/api/produits/1

# Créer un client
curl -X POST http://localhost:8086/api/clients \
  -H "Content-Type: application/json" \
  -d '{"nom":"Ben Ali","prenom":"Amine","email":"amine@test.tn","telephone":"0600000000","adresse":"Tunis"}'

# Cas d'erreur : identifiant invalide -> 400
curl -i http://localhost:8086/api/produits/abc

# Cas d'erreur : stock insuffisant -> 400
curl -i -X POST http://localhost:8086/api/commandes \
  -H "Content-Type: application/json" \
  -d '{"nomClient":"Ali","emailClient":"ali@test.tn","produitId":1,"quantite":9999}'
```

Résultats attendus : `200` sur les lectures, `201` sur les créations avec un `id` généré, diminution du stock après commande, `400` sur les requêtes invalides ou le stock insuffisant.

## 7. Structure du dépôt

```text
UniShop-Microservices/
├── product-service/              # Microservice produits + stock
├── order-service/                # Microservice commandes (appelle product-service)
├── customer-service/             # Microservice clients
├── gateway-service/              # API Gateway Spring Cloud Gateway
├── UniShop_Servlets_JSP_MySQL/   # Client web JSP/Servlets (WAR Tomcat)
└── database/
    └── init_microservices.sql    # Initialisation des 3 bases + données de démo
```
