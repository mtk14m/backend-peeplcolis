# 🚀 PeeplColis Backend

> API REST pour la plateforme PeeplColis - Gestion de livraisons et retours de colis pour commerçants. Architecture hexagonale modulaire avec Spring Boot 3.5 et Java 21.

## 📋 Table des matières

- [À propos](#-à-propos)
- [Architecture](#-architecture)
- [Stack technique](#-stack-technique)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Structure du projet](#-structure-du-projet)
- [Développement](#-développement)
- [Tests](#-tests)
- [Déploiement](#-déploiement)
- [Documentation API](#-documentation-api)
- [Contribution](#-contribution)

## 🎯 À propos

**PeeplColis Backend** est l'API REST qui alimente la plateforme de gestion de livraisons. Elle permet aux commerçants de créer des expéditions, gérer les retours et suivre leurs colis via une architecture robuste et scalable.

### Fonctionnalités principales

- 📦 **Gestion d'expéditions** : Création, suivi et génération d'étiquettes
- 🔄 **Gestion des retours** : Portail client avec calcul automatique de rentabilité
- 🏪 **Intégration transporteurs** : Multi-transporteurs (Colissimo, Mondial Relay, etc.)
- 📊 **Suivi en temps réel** : Webhooks et notifications
- 🔔 **Notifications** : Email, SMS, WhatsApp via RabbitMQ
- 💰 **Calcul de tarifs** : Optimisation automatique du transporteur

## 🏗 Architecture

Le projet suit une **architecture hexagonale (Ports & Adapters)** organisée en **modules autonomes** via **Spring Modulith**.

### Principes architecturaux

- **Séparation des responsabilités** : Domain (logique métier pure) / Application (orchestration) / Infrastructure (détails techniques)
- **Dependency Inversion** : Le domaine ne dépend jamais de l'infrastructure
- **Modularité** : Chaque module (shipping, returns, tracking) est isolé et peut évoluer indépendamment
- **Testabilité** : Logique métier testable sans base de données ni framework
- **Event-Driven** : Communication asynchrone via RabbitMQ entre modules

### Modules

```
com.peeplcolis.backend/
├── common/              # Kernel partagé (Value Objects, Utils)
│   └── domain/         # Address, Money, etc.
├── shipping/            # Module Expédition (cœur métier)
│   ├── domain/         # Entités, règles métier, interfaces
│   │   ├── model/      # Shipment, Parcel, ParcelSize, Weight
│   │   ├── exception/  # ShipmentException
│   │   └── gateway/    # ShipmentRepository, CarrierService
│   ├── application/     # Use Cases, DTOs
│   │   ├── usecase/    # CreateShipmentUseCase
│   │   └── dto/        # ShipmentRequest, ShipmentResponse
│   └── infrastructure/ # Détails techniques
│       ├── persistence/# JPA Entities, Repositories
│       ├── api/        # REST Controllers
│       └── adapter/    # ColissimoAdapter, RabbitMQPublisher
├── returns/             # Module Retours (à venir)
└── tracking/            # Module Suivi (à venir)
```

## 🛠 Stack technique

### Backend Core

| Technologie | Version | Usage |
|------------|---------|-------|
| **Java** | 21 (LTS) | Langage principal avec Virtual Threads |
| **Spring Boot** | 3.5.9 | Framework principal |
| **Spring Modulith** | 1.4.6 | Architecture modulaire |
| **Spring Data JPA** | - | Accès aux données |
| **Spring AMQP** | - | Intégration RabbitMQ |
| **Spring Data Redis** | - | Cache et sessions |

### Base de données & Messaging

| Technologie | Version | Usage |
|------------|---------|-------|
| **PostgreSQL** | 17+ | Base de données principale |
| **Flyway** | - | Migrations de base de données |
| **RabbitMQ** | 3.12+ | Message broker (tâches asynchrones) |
| **Redis** | 7+ | Cache et sessions |

### Outils de développement

| Technologie | Usage |
|------------|-------|
| **Lombok** | Réduction du boilerplate |
| **MapStruct** | Mapping DTO/Entity (à ajouter) |
| **Testcontainers** | Tests d'intégration avec vraies bases |
| **SpringDoc OpenAPI** | Documentation API automatique (à ajouter) |

### Observabilité & SRE

- **Spring Actuator** : Health checks, métriques
- **Prometheus** : Collecte de métriques (à configurer)
- **Logback** : Logging structuré JSON (à configurer)
- **Micrometer** : Métriques applicatives

## 📦 Prérequis

- **Java 21** (JDK) - [Installation](https://adoptium.net/)
- **Maven 3.8+** (ou utilisez `./mvnw` inclus dans le projet)
- **Docker & Docker Compose** (pour l'environnement de développement)
- **PostgreSQL 17+** (ou via Docker)
- **RabbitMQ 3.12+** (ou via Docker)
- **Redis 7+** (ou via Docker)

## 🚀 Installation

### 1. Cloner le repository

```bash
git clone <repository-url>
cd peeplcolis/backend-peeplcolis
```

### 2. Lancer l'infrastructure locale (Docker)

Créez un fichier `docker-compose.yml` à la racine du projet backend :

```yaml
services:
  postgres:
    image: postgres:17-alpine
    environment:
      POSTGRES_DB: peeplcolis
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  rabbitmq:
    image: rabbitmq:3.12-management-alpine
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

volumes:
  postgres_data:
```

Puis lancez :

```bash
docker-compose up -d
```

Cela démarre :
- PostgreSQL sur le port `5432`
- RabbitMQ sur le port `5672` (Admin UI : `http://localhost:15672` - guest/guest)
- Redis sur le port `6379`

### 3. Compiler et lancer l'application

```bash
# Avec Maven Wrapper (recommandé)
./mvnw clean install

# Lancer l'application
./mvnw spring-boot:run

# Ou avec Maven classique
mvn clean install
mvn spring-boot:run
```

L'application sera accessible sur `http://localhost:8080`

## ⚙️ Configuration

### Variables d'environnement

Créez un fichier `.env` à la racine du backend ou configurez les variables suivantes :

```bash
# Base de données
DB_HOST=localhost
DB_NAME=peeplcolis
DB_USER=postgres
DB_PASS=postgres

# RabbitMQ
RABBIT_HOST=localhost
RABBIT_PORT=5672
RABBIT_USER=guest
RABBIT_PASS=guest

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
```

### Fichier de configuration

Créez `src/main/resources/application.yml` (remplacez `application.properties`) :

```yaml
spring:
  application:
    name: peeplcolis-backend
  
  # Virtual Threads (Java 21)
  threads:
    virtual:
      enabled: true

  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:5432/${DB_NAME:peeplcolis}
    username: ${DB_USER:postgres}
    password: ${DB_PASS:postgres}
    hikari:
      maximum-pool-size: 10
      minimum-idle: 2

  rabbitmq:
    host: ${RABBIT_HOST:localhost}
    port: ${RABBIT_PORT:5672}
    username: ${RABBIT_USER:guest}
    password: ${RABBIT_PASS:guest}

  data:
    redis:
      host: ${REDIS_HOST:localhost}
      port: ${REDIS_PORT:6379}

# SRE & Observabilité
management:
  endpoints:
    web:
      exposure:
        include: health,info,prometheus,metrics
  endpoint:
    health:
      probes:
        enabled: true
  metrics:
    tags:
      application: ${spring.application.name}
```

### Profils Spring

- **`dev`** : Configuration de développement (logs détaillés)
- **`test`** : Configuration pour les tests (Testcontainers)
- **`prod`** : Configuration de production (optimisations)

```bash
# Lancer avec un profil spécifique
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## 📁 Structure du projet

```
backend-peeplcolis/
├── src/
│   ├── main/
│   │   ├── java/com/peeplcolis/backend/
│   │   │   ├── BackendApplication.java      # Point d'entrée Spring Boot
│   │   │   ├── common/                       # Kernel partagé
│   │   │   │   └── domain/                   # Value Objects (Address, Money)
│   │   │   └── shipping/                     # Module Expédition
│   │   │       ├── ShippingConfiguration.java
│   │   │       ├── domain/                   # Cœur métier (Java pur)
│   │   │       │   ├── model/                # Shipment, Parcel, ParcelSize, Weight
│   │   │       │   ├── exception/            # Exceptions métier
│   │   │       │   └── gateway/              # Interfaces (Repository, Service)
│   │   │       ├── application/               # Orchestration
│   │   │       │   ├── usecase/               # Use Cases
│   │   │       │   └── dto/                  # DTOs Request/Response
│   │   │       └── infrastructure/           # Détails techniques
│   │   │           ├── persistence/           # JPA Entities, Repositories
│   │   │           ├── api/                   # REST Controllers
│   │   │           └── adapter/               # Adapters externes (APIs transporteurs)
│   │   └── resources/
│   │       ├── application.yml               # Configuration (à créer)
│   │       └── db/migration/                  # Migrations Flyway (à créer)
│   └── test/
│       └── java/com/peeplcolis/backend/
│           ├── BackendApplicationTests.java
│           └── shipping/                      # Tests du module
├── pom.xml                                    # Dépendances Maven
├── docker-compose.yml                         # Infrastructure locale (à créer)
├── mvnw                                       # Maven Wrapper
└── README.md                                  # Ce fichier
```

## 💻 Développement

### Commandes utiles

```bash
# Compiler sans tests
./mvnw clean compile

# Lancer les tests
./mvnw test

# Générer le JAR
./mvnw clean package

# Vérifier l'architecture modulaire (Spring Modulith)
./mvnw spring-modulith:verify

# Lancer avec un profil spécifique
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

### Standards de code

- **Java 21** : Utilisation des records, pattern matching, virtual threads
- **Immutabilité** : Préférer les `record` pour les Value Objects
- **Validation** : Utiliser `@Valid` et les annotations Bean Validation
- **Logging** : Utiliser SLF4J avec contexte structuré : `log.info("Shipment created id={}", shipmentId)`
- **Tests** : Minimum 80% de couverture, tests d'intégration avec Testcontainers
- **Exceptions** : Créer des exceptions métier spécifiques, jamais de StackTrace exposée au client

### Workflow Git

1. Créer une branche depuis `main` : `git checkout -b feature/ma-feature`
2. Commiter régulièrement avec des messages clairs (Conventional Commits)
3. Pousser et créer une Pull Request
4. Code review obligatoire avant merge

### Dépendances à ajouter

Pour compléter la stack, ajoutez dans `pom.xml` :

```xml
<!-- RabbitMQ -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>

<!-- Redis -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<!-- Flyway -->
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-database-postgresql</artifactId>
</dependency>

<!-- OpenAPI/Swagger -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.6.0</version>
</dependency>

<!-- Logging structuré -->
<dependency>
    <groupId>net.logstash.logback</groupId>
    <artifactId>logstash-logback-encoder</artifactId>
    <version>7.4</version>
</dependency>

<!-- Métriques Prometheus -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

## 🧪 Tests

### Lancer tous les tests

```bash
./mvnw test
```

### Tests unitaires

Les tests unitaires testent la logique métier pure (sans Spring, sans DB).

```bash
./mvnw test -Dtest=*UnitTest
```

### Tests d'intégration

Les tests d'intégration utilisent Testcontainers pour lancer une vraie base PostgreSQL.

```bash
./mvnw test -Dtest=*IntegrationTest
```

### Coverage

```bash
# Ajouter JaCoCo dans pom.xml puis :
./mvnw clean test jacoco:report
# Ouvrir target/site/jacoco/index.html
```

## 🚢 Déploiement

### Build Docker

Créez un `Dockerfile` à la racine :

```dockerfile
# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /application
COPY . .
RUN ./mvnw clean package -DskipTests
RUN java -Djarmode=layertools -jar target/*.jar extract

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /application
COPY --from=builder /application/dependencies/ ./
COPY --from=builder /application/spring-boot-loader/ ./
COPY --from=builder /application/snapshot-dependencies/ ./
COPY --from=builder /application/application/ ./

ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
```

Puis :

```bash
# Construire l'image
docker build -t peeplcolis-backend:latest .

# Lancer le conteneur
docker run -p 8080:8080 \
  -e DB_HOST=postgres \
  -e RABBIT_HOST=rabbitmq \
  peeplcolis-backend:latest
```

### Kubernetes

Le projet est conçu pour être déployé sur Kubernetes avec :

- **ConfigMaps** : Configuration
- **Secrets** : Credentials
- **Deployments** : Application
- **Services** : Exposition
- **Ingress** : Routing

Voir le dossier `k8s/` pour les manifests (à créer).

### Health Checks

L'application expose des endpoints de santé :

- `GET /actuator/health` : État général
- `GET /actuator/health/liveness` : Liveness probe (K8s)
- `GET /actuator/health/readiness` : Readiness probe (K8s)
- `GET /actuator/metrics` : Métriques Prometheus
- `GET /actuator/info` : Informations sur l'application

## 📚 Documentation API

Une fois l'application lancée et SpringDoc configuré, accédez à la documentation interactive :

- **Swagger UI** : `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON** : `http://localhost:8080/v3/api-docs`

### Endpoints principaux (à implémenter)

```
POST   /api/v1/shipments              # Créer une expédition
GET    /api/v1/shipments/{id}         # Détails d'une expédition
GET    /api/v1/shipments               # Liste des expéditions
POST   /api/v1/shipments/{id}/label    # Générer l'étiquette
DELETE /api/v1/shipments/{id}         # Annuler une expédition
POST   /api/v1/returns                 # Créer un retour
GET    /api/v1/tracking/{number}       # Suivre un colis
GET    /api/v1/pricing                 # Calculer un tarif
```

## 🤝 Contribution

Les contributions sont les bienvenues ! Merci de suivre ces étapes :

1. Fork le projet
2. Créer une branche (`git checkout -b feature/AmazingFeature`)
3. Commiter vos changements (`git commit -m 'feat: Add some AmazingFeature'`)
4. Pousser vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

### Guidelines

- Respecter l'architecture hexagonale
- Ajouter des tests pour toute nouvelle fonctionnalité
- Documenter le code complexe
- Suivre les conventions de nommage Java
- Utiliser Conventional Commits pour les messages
- Mettre à jour le CHANGELOG.md

## 📝 License

[À définir]

## 👥 Équipe

- **Staff Engineer** : Architecture & Mentorat technique

## 🔗 Liens utiles

- [Documentation Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/reference/)
- [Java 21 Features](https://openjdk.org/projects/jdk/21/)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [RabbitMQ Documentation](https://www.rabbitmq.com/documentation.html)
- [Testcontainers](https://www.testcontainers.org/)

---

**Made with ❤️ by the PeeplColis Team**

