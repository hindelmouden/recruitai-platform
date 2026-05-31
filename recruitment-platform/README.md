# 🚀 Plateforme de Recrutement Intelligente - PFE

## Description
Plateforme de recrutement basée sur une architecture microservices avec IA, NLP et chatbot.

## Architecture
- **API Gateway** (port 8000) - Point d'entrée unique
- **User Service** (port 8081) - Gestion utilisateurs & rôles
- **CV Service** (port 8082) - Upload & gestion des CV
- **Job Service** (port 8083) - Gestion des offres d'emploi
- **Matching Service** (port 8084) - IA/NLP pour le scoring
- **Notification Service** (port 8085) - Notifications & OTP
- **Analytics Service** (port 8086) - Dashboard & statistiques
- **Chatbot Service** (port 8087) - Assistant IA

## Infrastructure
| Service       | URL                      |
|---------------|--------------------------|
| Keycloak      | http://localhost:8080    |
| MinIO         | http://localhost:9001    |
| Elasticsearch | http://localhost:9200    |
| Kibana        | http://localhost:5601    |
| Kafka         | localhost:9092           |
| PostgreSQL    | localhost:5432           |

## Démarrage rapide

### Prérequis
- Docker & Docker Compose
- Java 17
- Node.js 18+
- Angular CLI

### Lancer l'infrastructure
```bash
docker-compose up -d zookeeper kafka postgres keycloak minio elasticsearch kibana
```

### Lancer les microservices
```bash
docker-compose up -d
```

### Lancer le frontend Angular
```bash
cd frontend
npm install
ng serve
```

## Roles Keycloak
- `CANDIDATE` - Candidat
- `RECRUITER` - Recruteur RH
- `ADMIN` - Administrateur

## Kafka Topics
- `user-created` / `user-updated`
- `cv-uploaded` / `cv-parsed`
- `job-published` / `job-closed`
- `matching-requested` / `matching-completed`
- `notification-requested`
