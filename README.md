# Police d'Assurance

Microservice de gestion de polices d'assurance construit en **Event Sourcing** avec **Axon Framework**, architecture **hexagonale**, et couverture **BDD** partagée entre backend et frontend.

## 1. Présentation

### Énoncé de l'exercice

Créer une application qui permet de :
- Lister les polices d'assurance
- Créer une police d'assurance
- Lire une police d'assurance
- Éditer une police d'assurance

#### Objet métier : Police d'assurance

| Champ | Type | Éditable | Validation |
|-------|------|----------|------------|
| Identifiant | Integer | Non | Autogénéré, obligatoire, unique, non null |
| Nom | String | Oui | Non null, non vide |
| Statut | Enum: ACTIVE, INACTIVE | Oui | Non null |
| Date de début de couverture | Date | Oui | Non null, obligatoire |
| Date de fin de couverture | Date | Oui | Non null, obligatoire |
| Date de création | Date | Non | Autogénéré |
| Date de mise à jour | Date | Non | Autogénéré |

#### Contraintes

- Langage : **Java**
- Stockage : **base de données relationnelle**

#### Options réalisées

- [x] Spring Data JPA (adapté : Spring JDBC + Liquibase + Event Sourcing Axon)
- [x] Dockerfile pour conteneurisation (backend + frontend)
- [x] SPA React consommant l'API (lister, créer, lire, éditer)
- [x] Authentification OAuth2/OIDC avec Keycloak (3 rôles : READER, UNDERWRITER, ADMIN)
- [x] Pagination et recherche par filtres (nom, statut)

#### Écart par rapport à l'énoncé

- **Identifiant** : UUID (String) au lieu de Integer — choix imposé par Axon Framework pour les identifiants d'aggregate en Event Sourcing

---

## 2. Démarrage rapide

### Prérequis

| Outil | Version | Usage | Installation |
|-------|---------|-------|--------------|
| **Java (JDK)** | 25+ | Compiler et exécuter le backend Spring Boot | [Adoptium](https://adoptium.net/) ou `brew install openjdk@25` |
| **Maven** | 3.9+ | Build du backend (si pas de `./mvnw` dans le projet) | `brew install maven` ou [maven.apache.org](https://maven.apache.org/) |
| **Docker** | 24+ | Conteneurisation (Keycloak, backend, frontend) | [docker.com](https://www.docker.com/get-started/) |
| **Docker Compose** | v2+ | Orchestration multi-conteneurs | Inclus avec Docker Desktop / `brew install docker-compose` |
| **Node.js** | 20+ | Développement frontend (hot-reload, tests BDD) | [nodejs.org](https://nodejs.org/) ou `brew install node` |
| **npm** | 10+ | Gestion des dépendances frontend | Inclus avec Node.js |
| **Make** | - | Exécution des targets de développement | Préinstallé sur macOS/Linux |

> **Note** : pour un lancement **uniquement via Docker** (`make start`), seuls Java, Maven, Docker et Make sont nécessaires. Node.js n'est requis que pour le développement frontend avec hot-reload (`make start-frontend`) et les tests BDD frontend (`npm run test:bdd`).

#### Vérification de l'installation

```bash
java -version       # openjdk 25.x ou supérieur
mvn -version        # Apache Maven 3.9.x ou supérieur
docker --version    # Docker 24.x ou supérieur
docker compose version  # Docker Compose v2.x
node -v             # v20.x ou supérieur
npm -v              # 10.x ou supérieur
make -v             # GNU Make
```

#### Dépendances et registries

Aucune configuration de repository supplémentaire n'est nécessaire :

- **Backend (Maven)** : toutes les dépendances proviennent de [Maven Central](https://repo.maven.apache.org/maven2/). Le POM parent est `org.springframework.boot:spring-boot-starter-parent` (public). Aucun Nexus privé requis.
- **Frontend (npm)** : toutes les dépendances proviennent de [npmjs.com](https://www.npmjs.com/). Pas de `.npmrc` ni de registry privé.

Le projet est **autonome** : `mvn install` et `npm install` fonctionnent sans configuration Maven `settings.xml` ou npm registry supplémentaire.

### Lancement via Docker

```bash
make start
# ou directement :
./scripts/start-local.sh
```

Ce script :
1. Compile le backend (`mvn install -DskipTests`)
2. Construit les images Docker (backend + frontend)
3. Démarre Axon Server, Keycloak, le backend et le frontend
4. Attend que tous les services soient prêts
5. Affiche les URLs et les utilisateurs de test

| Service | URL |
|---------|-----|
| Frontend | http://localhost:5175 |
| API REST | http://localhost:8080/api/insurance-policies |
| Axon Server | http://localhost:8024 (dashboard) |
| Keycloak | http://localhost:8280 (admin/admin) |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |

Pour arrêter : `make stop`

### Lancement sans Docker (dev local)

```bash
make start-dev       # Backend (Spring Boot) + Frontend (Vite) en parallèle
make start-backend   # Backend seul
make start-frontend  # Frontend seul
```

### Commandes Make

Taper `make` ou `make help` pour afficher toutes les targets disponibles :

| Target | Description |
|--------|-------------|
| `make compile` | Compile le backend (sans tests) |
| `make compile-tests` | Compile le backend + les tests |
| `make test-unit` | Tests unitaires (hors Cucumber) |
| `make test-domain` | Tests BDD couche domain (logique pure) |
| `make test-application` | Tests BDD couche application (Spring context) |
| `make test-exposition` | Tests BDD couche exposition (HTTP + sécurité) |
| `make test-bdd` | Tests BDD backend (3 couches) |
| `make test-bdd-wip` | Tests BDD tagués `@wip` uniquement |
| `make test-repository` | Tests infrastructure (JdbcTest) |
| `make test-all` | Tous les tests backend (BDD + ArchUnit) |
| `make verify` | Compile + tous les tests backend |
| `make test-frontend` | Compile TypeScript + build Vite |
| `make test-frontend-bdd` | Tests BDD frontend (Cucumber.js + Playwright) |
| `make start` | Démarrer tout via Docker |
| `make start-dev` | Démarrer backend + frontend sans Docker |
| `make start-backend` | Démarrer le backend seul (Spring Boot) |
| `make start-frontend` | Démarrer le frontend seul (Vite) |
| `make stop` | Arrêter tout (Docker + processus locaux) |
| `make clean` | Nettoyer (Maven + node_modules + dist + reports) |

### Frontend (développement)

```bash
cd frontend
npm install
npm run dev              # Serveur Vite (port 5175, proxy /api → localhost:8080)
npm run test:bdd         # Tests Cucumber.js + Playwright
npm run test:bdd:coverage  # Tests + rapport de couverture Istanbul
```

#### Configuration locale (`dev-local.mk`)

`dev.mk` utilise `./mvnw` et le mode silencieux (`-q`) par défaut. Ce projet n'incluant pas de Maven wrapper, il faut créer un fichier `dev-local.mk` **à la racine du projet** pour surcharger ces valeurs :

```makefile
MAVEN := mvn
MAVEN_OPTS = -f backend/pom.xml
```

- `MAVEN := mvn` — utilise Maven système au lieu de `./mvnw`
- `MAVEN_OPTS` sans `-q` — affiche les logs Maven (compilation, tests, résultats)

Ce fichier est **gitignored** : chaque développeur peut adapter sa configuration locale (chemin Maven, options de verbosité) sans impacter le projet.

---

## 3. Fonctionnalités

### Règles métier

| Règle | Détail |
|-------|--------|
| Nom obligatoire | Le nom ne peut être ni vide ni null |
| Cohérence des dates | La date de fin doit être >= à la date de début |
| Dates obligatoires | Les dates de début et de fin sont requises |
| Statut valide | Doit être ACTIVE ou INACTIVE |
| Statut par défaut | ACTIVE si non spécifié à la création |
| Conservation du statut | L'update sans statut conserve le statut existant |
| Pas de suppression | Une police n'est jamais supprimée, elle passe INACTIVE |

### API REST

| Méthode | Endpoint | Description | Rôles |
|---------|----------|-------------|-------|
| `GET` | `/api/insurance-policies?name=&status=&page=0&size=20` | Rechercher avec pagination | READER, UNDERWRITER, ADMIN |
| `GET` | `/api/insurance-policies/{id}` | Lire une police par ID | READER, UNDERWRITER, ADMIN |
| `POST` | `/api/insurance-policies` | Créer une police | UNDERWRITER, ADMIN |
| `PUT` | `/api/insurance-policies/{id}` | Modifier une police | UNDERWRITER, ADMIN |

#### Pagination et filtres

La liste des polices supporte la pagination et le filtrage :

| Paramètre | Type | Défaut | Description |
|-----------|------|--------|-------------|
| `name` | String | - | Recherche partielle sur le nom (insensible à la casse) |
| `status` | String | - | Filtrer par statut (`ACTIVE` ou `INACTIVE`) |
| `page` | int | 0 | Numéro de page (commence à 0) |
| `size` | int | 20 | Nombre d'éléments par page (max 100) |

Réponse paginée :
```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 42,
  "totalPages": 3
}
```

#### Gestion des erreurs

Les erreurs suivent le format [RFC 7807 ProblemDetail](https://www.rfc-editor.org/rfc/rfc7807) avec i18n (EN + FR via `Accept-Language`) :

| Code HTTP | Signification |
|-----------|---------------|
| 400 | Erreur de validation (nom vide, dates incohérentes, statut invalide) |
| 401 | Non authentifié (token JWT absent ou invalide) |
| 403 | Accès refusé (rôle insuffisant) |
| 404 | Police introuvable |

### Interface utilisateur

Le frontend React adapte l'affichage selon le rôle de l'utilisateur :

| Élément | READER | UNDERWRITER / ADMIN |
|---------|--------|---------------------|
| Liste des polices | Oui | Oui |
| Détail d'une police | Oui | Oui |
| Bouton "Create Policy" | Non | Oui |
| Bouton "Edit" | Non | Oui |
| Bouton "Deactivate" | Non | Oui (polices ACTIVE uniquement) |
| Barre de recherche / filtres | Oui | Oui |
| Pagination | Oui | Oui |

---

## 4. Architecture

### Event Sourcing + CQRS avec Axon Framework

L'état n'est pas stocké directement en base — il est reconstruit à partir de la séquence d'événements.

```
                    ┌─────────────────┐
                    │   REST Client   │
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │    Resource     │  Exposition (Spring @RestController)
                    │  (REST API)     │
                    └───┬─────────┬───┘
                        │         │
              ┌─────────▼──┐  ┌──▼──────────┐
              │ CommandPort │  │  QueryPort  │  Domain (interfaces)
              └─────────┬──┘  └──┬──────────┘
                        │        │
              ┌─────────▼──┐  ┌──▼──────────┐
              │ Command    │  │ Projection  │  Infrastructure
              │ Service    │  │ (JDBC)      │
              └─────────┬──┘  └──┬──────────┘
                        │        │
              ┌─────────▼──┐  ┌──▼──────────┐
              │ CommandGW  │  │ insurance_  │
              │ (Axon)     │  │ policy_view │  Read model (H2/PostgreSQL)
              └─────────┬──┘  └─────────────┘
                        │
              ┌─────────▼──────────┐
              │    Aggregate       │  Domain (Event Sourced)
              │ @CommandHandler    │
              │ @EventSourcingHdlr │
              └─────────┬──────────┘
                        │
              ┌─────────▼──────────┐
              │   Axon Server      │  Event Store
              │   (Event Store)    │
              └────────────────────┘
```

**Côté écriture (Command)** : les commandes sont envoyées via le `CommandGateway` à l'aggregate qui valide les règles métier et émet des événements.

**Côté lecture (Query)** : une projection écoute les événements et maintient une table de lecture `insurance_policy_view` via `JdbcTemplate`. Supporte la pagination et le filtrage.

### Flux de messages

```
POST /api/insurance-policies
  │
  ▼
InsurancePolicyCommandService (application)
  │  commandGateway.sendAndWait(CreateInsurancePolicyCommand)
  ▼
AxonInsurancePolicyAggregate (application/axon)
  │  @CommandHandler → InsurancePolicyValidator.validate() → apply(InsurancePolicyCreatedEvent)
  │  @EventSourcingHandler → met à jour l'état interne (id, status)
  ▼
Event Store (persiste l'événement)
  │
  ▼
InsurancePolicyProjection (infrastructure)
  │  @EventHandler → INSERT dans insurance_policy_view
  ▼
GET /api/insurance-policies?name=Home
  │  queryPort.search(criteria) → SELECT avec LIKE + LIMIT/OFFSET
  ▼
PageResponse JSON
```

### Architecture hexagonale

```
com.tinubu.insurance.policy
├── domain/                         Pure Java, zéro import framework
│   ├── model/                      Value objects, validateur, types de recherche
│   │                               (InsurancePolicy, InsurancePolicyValidator, PolicyFilter,
│   │                                PolicyStatus, SearchResult)
│   ├── command/                    Intentions métier (records : Create/UpdateInsurancePolicyCommand)
│   ├── event/                      Faits passés (records : Created/UpdatedEvent, avec PolicyStatus)
│   ├── error/                      InsurancePolicyErrors (enum i18n) + InsurancePolicyException
│   └── port/                       InsurancePolicyCommandPort, InsurancePolicyQueryPort
├── application/
│   ├── axon/                       AxonInsurancePolicyAggregate (@Aggregate, @CommandHandler)
│   └── InsurancePolicyCommandService   Orchestration via CommandGateway, retourne Either
├── infrastructure/
│   ├── projection/                 InsurancePolicyProjection (@EventHandler + QueryPort impl)
│   └── mock/                       InMemoryInsurancePolicyProjection (tests)
└── exposition/
    └── rest/api/                   InsurancePolicyResource, PageResponse, PolicyRequest
```

Les dépendances pointent vers l'intérieur : `infrastructure → application → domain ← exposition`. Garanti par **9 règles ArchUnit** (dont `domain_should_not_depend_on_axon`).

> **Pourquoi découper le domaine en sous-packages ?** Commandes, événements, erreurs et entités sont tous des objets du modèle de domaine. Le découpage par type (`command/`, `event/`, `error/`, `model/`, `port/`) est une convention DDD/CQRS qui améliore la lisibilité quand le domaine grandit. Le package `model/` contient les value objects, le validateur (`InsurancePolicyValidator`) et les types de recherche — zéro état mutable, zéro framework.

### Validations et Aggregate Axon

Le domaine est 100% pur (zéro import framework). Les validations vivent dans `InsurancePolicyValidator` (statique, sans état). L'aggregate Axon (`AxonInsurancePolicyAggregate`) délègue la validation au domaine :

```java
// domain/model/InsurancePolicyValidator.java — pur Java, statique
public final class InsurancePolicyValidator {

    public static void validate(String name, LocalDate startDate, LocalDate endDate) {
        if (name == null || name.isBlank()) throw new InsurancePolicyException(EMPTY_NAME);
        if (startDate == null) throw new InsurancePolicyException(MISSING_START_DATE);
        if (endDate == null) throw new InsurancePolicyException(MISSING_END_DATE);
        if (endDate.isBefore(startDate)) throw new InsurancePolicyException(INVALID_DATE_RANGE);
    }

    public static PolicyStatus effectiveStatus(PolicyStatus requested, PolicyStatus current) {
        return requested != null ? requested : current;
    }
}

// application/axon/AxonInsurancePolicyAggregate.java — aggregate Axon autonome
@Aggregate
public class AxonInsurancePolicyAggregate {

    @CommandHandler
    public AxonInsurancePolicyAggregate(CreateInsurancePolicyCommand cmd) {
        InsurancePolicyValidator.validate(cmd.name(), cmd.startDate(), cmd.endDate());
        apply(new InsurancePolicyCreatedEvent(cmd.id(), cmd.name(),
                InsurancePolicyValidator.effectiveStatus(cmd.status(), ACTIVE), ...));
    }

    @EventSourcingHandler
    public void on(InsurancePolicyCreatedEvent event) {
        this.id = event.id();
        this.status = event.status();
    }
}
```

L'aggregate ne persiste jamais son état directement. Il émet des événements stockés dans l'Event Store (Axon Server). L'état est reconstruit en rejouant les événements.

---

## 5. Sécurité

### Keycloak + OAuth2 Resource Server

L'application utilise **Keycloak 26** comme serveur d'identité et **Spring Security OAuth2 Resource Server** pour la validation des tokens JWT.

```
Frontend (SPA) ──login──▶ Keycloak (port 8280)
         ◀──JWT token──
Frontend ──Bearer token──▶ Backend (port 8080)
         valide JWT via issuer-uri
```

Le frontend utilise `keycloak-js` pour l'authentification. Le backend valide les tokens JWT et extrait les rôles depuis la claim `realm_access.roles` via `JwtRoleConverter`.

### Contrôle d'accès

Les autorisations sont appliquées **au niveau HTTP par la `SecurityFilterChain`** (`SecurityConfig.java`), pas au niveau des méthodes du contrôleur. Spring Security intercepte la requête **avant** qu'elle n'atteigne `InsurancePolicyResource` : un READER qui tente un POST reçoit un `403 Forbidden` sans que le contrôleur ne soit invoqué.

| Rôle | GET | POST | PUT | DELETE | Description |
|------|-----|------|-----|--------|-------------|
| **READER** | oui | non | non | non | Consultation seule |
| **UNDERWRITER** | oui | oui | oui | non | Gestion des polices |
| **ADMIN** | oui | oui | oui | oui | Accès complet |

> **Note** : aucun endpoint DELETE n'est exposé actuellement. La règle `DELETE → ADMIN` est configurée préventivement dans la `SecurityFilterChain` pour sécuriser tout futur endpoint de suppression.

### Utilisateurs de test

| Utilisateur | Mot de passe | Rôle |
|-------------|-------------|------|
| `admin` | `admin` | ADMIN |
| `underwriter` | `underwriter` | UNDERWRITER |
| `reader` | `reader` | READER |

### Console Keycloak

Administration : http://localhost:8280 (admin/admin)

Configuration : realm `insurance-policy`, client `insurance-policy-app` (public SPA), `directAccessGrantsEnabled` pour les tests E2E.

---

## 6. Tests

### Stratégie : BDD double loop

Un répertoire unique `specifications/` contient les feature files Gherkin, consommés par le backend ET le frontend :

```
specifications/
  features/insurance-policy/
    insurance-policy.feature
```

### Tags Gherkin

| Tag | Domain | Application | Exposition | E2E | Frontend |
|-----|--------|-------------|------------|-----|----------|
| *(aucun)* | exécute | exécute | exécute | exécute | exécute |
| `@frontend-only` | ignore | ignore | ignore | ignore | exécute |
| `@backend-only` | exécute | exécute | exécute | exécute | ignore |
| `@exposition-only` | ignore | ignore | exécute | ignore | ignore |
| `@wip` | ignore | ignore | ignore | ignore | ignore |

### Backend : 3 couches Cucumber

Chaque couche exécute les **mêmes scénarios** avec des step definitions différentes :

| Couche | Spring ? | Quoi | Comment |
|--------|----------|------|---------|
| **Domain** | Non | Logique pure | `DefaultConfigurer` Axon + projection in-memory |
| **Application** | `@SpringBootTest` + H2 | Services + projection JDBC | `CommandGateway` + ports |
| **Exposition** | `@SpringBootTest(RANDOM_PORT)` | HTTP complet + sécurité | RestAssured + mock JWT |

La couche exposition teste aussi les **autorisations** : un scénario `@exposition-only` vérifie qu'un READER reçoit 403 sur un POST.

### E2E : tests contre l'infrastructure réelle

Le module `e2e` (`backend/e2e/`) exécute les scénarios Cucumber contre une instance déployée avec un vrai Keycloak (authentification `direct-access-grant`). Il nécessite que Keycloak et le backend soient démarrés (`make start`).

Le module e2e est exclu du build par défaut. Pour l'activer :

```bash
mvn verify -Pe2e          # build complet + tests E2E
```

> Sans le profil `-Pe2e`, `mvn verify` exécute uniquement les 102 tests des modules `insurance-policy` et `app`, sans dépendance à une infrastructure externe.

### Frontend : Cucumber.js + Playwright

Les **mêmes scénarios Gherkin** que le backend, implémentés via Playwright :

- **CustomWorld** : Playwright Browser/Page + Page Objects + ApiMock
- **Page Objects** : `ListPage`, `FormPage`, `DetailPage`
- **ApiMock** : interception réseau Playwright, simule l'API backend (retourne des `PageResponse`)

### Couverture de code

| Métrique | Backend (JaCoCo) | Frontend (Istanbul) |
|----------|-------------------|---------------------|
| **Instructions/Lines** | 100% | 96% |
| **Branches** | 100% | 81% |
| **Tests** | 102 | 18 scénarios, 96 steps |

Frontend : `vite-plugin-istanbul` instrumente le code quand `VITE_COVERAGE=true`. Le hook Cucumber `After` extrait `window.__coverage__` via Playwright. `nyc` fusionne et génère le rapport.

```bash
# Backend
mvn test -f backend/pom.xml -pl insurance-policy   # 102 tests

# Frontend
npm run test:bdd:coverage                           # 18 scénarios + rapport coverage
```

### Infrastructure de test

- **Mock JWT (exposition)** : `TestJwtDecoder` parse des tokens `sub=x;roles=Y` sans cryptographie, `TestSecurityConfig` avec custom `BearerTokenResolver`
- **Keycloak réel (E2E)** : les tests E2E obtiennent un vrai token via `direct-access-grant`
- **ApiMock (frontend)** : interception Playwright `page.route()` retournant des `PageResponse` mockés

---

## 7. Observabilité

### Logging Axon

Le flux Axon est loggé automatiquement sous le logger `axon.messages` :

```
[COMMAND]    CreateInsurancePolicyCommand | aggregateId=...
[EVENT]      InsurancePolicyCreatedEvent  | aggregateId=...
[PROJECTION] ...projection handling InsurancePolicyCreatedEvent
```

Pour désactiver : `logging.level.axon.messages=OFF` dans `application.properties`.

### Spring Actuator

```
GET /actuator/health   — état de l'application (UP/DOWN)
GET /actuator/info     — informations applicatives
```

### Axon Server Dashboard

En production (avec Axon Server), un dashboard est disponible à http://localhost:8024 :

- **Events** : parcourir l'Event Store — chaque événement avec son payload JSON
- **Commands** : voir les commandes dispatchées, leur statut, temps d'exécution
- **Applications** : instances connectées et leurs handlers

Le dashboard permet d'**inspecter un aggregate** (voir la séquence d'événements), **rejouer des événements** (reconstruire une projection) et **diagnostiquer** les erreurs.

Axon Server est inclus dans le `docker-compose.yml` principal et démarre automatiquement avec `make start`.

> **Note** : les tests BDD (Cucumber) utilisent un `InMemoryEventStorageEngine` pour l'isolation et ne nécessitent pas Axon Server.

### Consulter les événements stockés

#### Via le dashboard Axon Server (http://localhost:8024)

1. **Par aggregate** : onglet *Search* → entrer l'ID de la police → voir tous les événements dans l'ordre chronologique (Created, Updated...)
2. **Par type** : filtrer par `InsurancePolicyCreatedEvent` ou `InsurancePolicyUpdatedEvent`
3. **Par plage de dates** : sélectionner un intervalle temporel

Chaque événement affiche son payload JSON complet, le timestamp, le numéro de séquence et l'aggregate ID.

#### Via l'API REST d'Axon Server

```bash
# Lister les événements d'un aggregate par son ID (format SSE)
curl -s http://localhost:8024/v1/events?aggregateId=<policy-id>

# Exemple de réponse (Server-Sent Events)
data:{"messageIdentifier":"...","aggregateIdentifier":"02013669-...","aggregateSequenceNumber":0,
  "aggregateType":"AxonInsurancePolicyAggregate",
  "payload":{"data":"{\"id\":\"...\",\"name\":\"Home Insurance\",\"status\":\"ACTIVE\",...}",
  "type":"com.tinubu.insurance.policy.domain.event.InsurancePolicyCreatedEvent"},
  "timestamp":1780592759794}

data:{"messageIdentifier":"...","aggregateSequenceNumber":1,
  "payload":{"data":"{\"name\":\"Updated Name\",\"status\":\"INACTIVE\",...}",
  "type":"com.tinubu.insurance.policy.domain.event.InsurancePolicyUpdatedEvent"},
  "timestamp":1780592759957}
```

#### En mode local (sans Axon Server)

Les événements sont persistés dans Axon Server et consultables entre les redémarrages. Pour suivre les événements en temps réel dans les logs applicatifs :

```bash
docker logs -f insurance-policy | grep "\[EVENT\]"
```

---

## 8. Référence

### Structure des modules

```
insurance-policy/
├── backend/                             Modules Maven
│   ├── insurance-policy/                Module métier (hexagonal)
│   ├── app/                             Bootstrap Spring Boot (Security, config)
│   ├── e2e/                             Tests E2E (RestAssured + Keycloak)
│   ├── Dockerfile                       Image backend
│   └── pom.xml                          POM parent Maven
├── frontend/                            React + TypeScript + Vite + keycloak-js
│   └── Dockerfile                       Image frontend (nginx)
├── keycloak/                            Configuration Keycloak
│   ├── Dockerfile                       Image Keycloak avec realm importé
│   └── realm-config.json                Realm, rôles, client, utilisateurs de test
├── specifications/                      Feature files Gherkin (source unique)
├── scripts/                             Scripts shell et Make
│   ├── dev.mk                           Targets Make (test, start, stop, clean)
│   └── start-local.sh                   Build + démarrage Docker complet
├── docker-compose.yml                   Axon Server + Keycloak + Backend + Frontend
└── Makefile                             Include scripts/dev.mk
```

### Stack technique

| Composant | Technologie |
|-----------|-------------|
| Langage | Java 25, TypeScript |
| Framework backend | Spring Boot 3, Axon Framework 4.10 |
| Event Store | Axon Server (local + prod), in-memory (tests unitaires) |
| Base de données | H2 (local/test), PostgreSQL (prod) |
| Migrations | Liquibase (SQL changesets) |
| Frontend | React 19, Vite 8, react-router-dom |
| Authentification | Keycloak 26 (OAuth2/OIDC), Spring Security OAuth2 Resource Server |
| Tests BDD backend | Cucumber JVM — 3 couches (domain / application / exposition) |
| Tests BDD frontend | Cucumber.js + Playwright |
| Tests architecture | ArchUnit (9 règles hexagonales) |
| Couverture backend | JaCoCo (100%) |
| Couverture frontend | Istanbul (vite-plugin-istanbul) + nyc (100% lines) |
| Error handling | Vavr `Either<InsurancePolicyErrors, T>` |
| i18n | Spring MessageSource (EN + FR) |
| API documentation | OpenAPI / Swagger UI |
| Conteneurisation | Docker, docker-compose |

### Variables d'environnement

#### Backend

| Variable | Requis | Défaut | Description |
|----------|--------|--------|-------------|
| `DB_URL` | Oui | - | URL JDBC (read model) |
| `DB_USERNAME` | Oui | - | Utilisateur BDD |
| `DB_PASSWORD` | Oui | - | Mot de passe BDD |
| `AXON_AXONSERVER_SERVERS` | Non | `localhost:8124` | Adresse Axon Server |
| `SERVER_PORT` | Non | `8080` | Port HTTP |
| `CORS_ALLOWED_ORIGINS` | Non | `http://localhost:5175` | Origines CORS autorisées |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | Non | `http://localhost:8280/realms/insurance-policy` | Issuer JWT (validation du token) |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_JWK_SET_URI` | Non | `http://localhost:8280/realms/insurance-policy/protocol/openid-connect/certs` | URI des clés publiques JWT |

#### Frontend

| Variable | Défaut | Description |
|----------|--------|-------------|
| `VITE_API_BASE_URL` | *(vide = same-origin)* | URL de base de l'API |
| `VITE_KEYCLOAK_URL` | `http://localhost:8280` | URL Keycloak |
| `VITE_KEYCLOAK_REALM` | `insurance-policy` | Realm Keycloak |
| `VITE_KEYCLOAK_CLIENT_ID` | `insurance-policy-app` | Client ID Keycloak |
| `VITE_SKIP_AUTH` | `false` | Bypass Keycloak (tests BDD) |
| `VITE_COVERAGE` | `false` | Active l'instrumentation Istanbul |

### Glossaire

| Concept | Définition |
|---------|------------|
| **Event Sourcing** | Pattern où l'état est reconstruit à partir de la séquence d'événements persistés. Avantage : historique complet, audit natif, capacité de rejouer. |
| **CQRS** | Séparation des opérations d'écriture (commandes) et de lecture (requêtes) en deux modèles distincts. |
| **Commande** | Intention de modifier l'état. Ex : `CreateInsurancePolicyCommand`. Validée par l'aggregate, peut être rejetée. |
| **Événement métier** | Fait passé et immutable. Ex : `InsurancePolicyCreatedEvent`. Persisté dans l'Event Store, jamais modifié. |
| **Aggregate** | Entité racine du domaine — reçoit les commandes, applique les règles métier, émet des événements. Frontière de consistance transactionnelle. |
| **Event Store** | Base de données spécialisée stockant les événements de manière ordonnée et immutable. |
| **Projection** | Modèle de lecture construit à partir des événements. Jetable et reconstituable par replay. |
| **CommandGateway** | Composant Axon qui dispatch les commandes vers le bon aggregate. |
| **Architecture hexagonale** | Code organisé en couches concentriques (domain → application → infrastructure → exposition). Dépendances vers l'intérieur. |
| **Port** | Interface définie dans le domaine. Isole le domaine des détails techniques. |
| **Adaptateur** | Implémentation concrète d'un port. Vit dans la couche infrastructure. |
| **Either** | Type Vavr (`Either<L, R>`) représentant un résultat : erreur (`Left`) ou succès (`Right`). Remplace les exceptions métier. |
| **PageResponse** | Enveloppe de pagination : `content`, `page`, `size`, `totalElements`, `totalPages`. |
