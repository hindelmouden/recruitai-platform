# 🤖 RecruitAI - Plateforme Intelligente de Recrutement

<div align="center">

![Status](https://img.shields.io/badge/Status-Active-success?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring](https://img.shields.io/badge/Spring_Boot-3.x-green?style=for-the-badge&logo=spring)
![Angular](https://img.shields.io/badge/Angular-17-red?style=for-the-badge&logo=angular)
![Docker](https://img.shields.io/badge/Docker-Ready-blue?style=for-the-badge&logo=docker)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

**Une plateforme de recrutement intelligente utilisant l'IA et le NLP pour matcher les CV aux offres d'emploi**

[Demo](#-démonstration) • [Fonctionnalités](#-fonctionnalités) • [Architecture](#%EF%B8%8F-architecture) • [Installation](#-installation) • [Captures](#-captures-décran)

</div>

---

## 📖 À propos du projet

**RecruitAI** est une plateforme de recrutement intelligente développée dans le cadre d'un Projet de Fin d'Études (PFE) Master. Elle vise à révolutionner le processus de recrutement en automatisant le matching entre les CV des candidats et les offres d'emploi grâce à l'**Intelligence Artificielle** et au **Traitement Automatique du Langage Naturel (NLP)**.

### 🎯 Problématique

- 📈 Les recruteurs reçoivent en moyenne **250 CV par offre**
- ⏱️ Moins de **30 secondes** sont consacrées à chaque CV
- 😩 Risque élevé de **passer à côté** de candidats qualifiés
- 🔍 Manque de **personnalisation** dans les recommandations

### 💡 Solution

Un système de **matching multi-critères pondéré** qui combine :
- 🧠 Détection automatique du **profil métier**
- 📊 Score de matching sur **5 dimensions**
- 🎯 Recommandations **personnalisées**
- 🤖 Chatbot IA intégré (Ollama + Mistral)

---

## ✨ Fonctionnalités

### 👤 Pour les Candidats
- 🔐 Inscription avec **vérification OTP email**
- 📄 Upload de CV avec **extraction automatique** (PDFBox)
- 💼 Consultation des offres avec **scores de matching IA**
- 🎯 Filtrage avancé (compétences, salaire, localisation)
- ✅ Postulation en un clic
- 📋 Suivi des candidatures (PENDING, ACCEPTED, REJECTED)
- 🤖 **Chatbot IA** pour conseils personnalisés
- 📧 **Notifications email** automatiques (acceptation/refus)

### 🏢 Pour les Recruteurs
- 📊 Dashboard avec **graphiques Chart.js**
- ➕ Création/modification/suppression d'offres
- 👥 Liste des candidats avec **scores IA**
- 🥇 Système de **médailles** (Or, Argent, Bronze)
- 🔍 Détails IA approfondis :
  - Score profil
  - Score compétences
  - Score expérience
  - Score formation
  - Score soft skills
- ✅ Accepter/Refuser avec notifications email automatiques
- 📈 Statistiques en temps réel

### ⚙️ Pour les Administrateurs
- 👥 CRUD complet des utilisateurs
- 🔄 Activation/désactivation des comptes
- 📊 Dashboard global avec analytics
- 📈 Statistiques par rôle (admin, recruteur, candidat)
- 🏆 Top compétences demandées

---

## 🤖 Intelligence Artificielle

### Algorithme de Matching Multi-critères

```
Score = 0.30 × P + 0.30 × S + 0.20 × E + 0.10 × F + 0.10 × SS

Où :
P  = Profil métier (30%)
S  = Skills techniques (30%)
E  = Expérience (20%)
F  = Formation (10%)
SS = Soft Skills (10%)
```

### 🎯 Profils détectés (10)
- 🧪 Data Scientist
- 💻 Full Stack Developer
- ⚙️ Backend Developer
- 🎨 Frontend Developer
- 📱 Mobile Developer
- 🚀 DevOps Engineer
- 🔒 Cybersecurity Engineer
- 🧪 QA Engineer
- 📊 Product Manager
- 📡 Data Engineer

### 🤖 Chatbot intelligent
- Modèle **Mistral 7B** via **Ollama** (local)
- Mémoire conversationnelle
- Contexte du CV utilisateur
- Conseils personnalisés en français

---

## 🏗️ Architecture

### Architecture Microservices

```
┌─────────────────────────────────────────────────────────────┐
│                     Angular Frontend (4200)                  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                   API Gateway (8000)                         │
│                  Spring Cloud Gateway                        │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────┬───────────┼───────────┬─────────┐
        ▼         ▼           ▼           ▼         ▼
   ┌────────┐ ┌────────┐ ┌─────────┐ ┌─────────┐ ┌────────┐
   │  User  │ │   CV   │ │  Jobs   │ │Matching │ │  Chat  │
   │ (8081) │ │ (8082) │ │ (8083)  │ │ (8084)  │ │ (8087) │
   └────────┘ └────────┘ └─────────┘ └─────────┘ └────────┘
        │         │           │           │         │
        ▼         ▼           ▼           ▼         ▼
   ┌────────────────────────────────────────────────────────┐
   │              PostgreSQL (8 databases)                   │
   └────────────────────────────────────────────────────────┘
```

### 🛠️ Stack Technique

**Backend** :
- ☕ Java 17
- 🍃 Spring Boot 3.x
- 🌐 Spring Cloud Gateway
- 🔒 Spring Security + OAuth2
- 🗃️ Spring Data JPA + Hibernate
- 📨 Apache Kafka (messagerie async)
- 📧 Spring Mail (notifications)

**Frontend** :
- 🅰️ Angular 17 (Standalone Components)
- 📘 TypeScript
- 📊 Chart.js (graphiques)
- 🔐 Keycloak Angular
- 🎨 CSS3 avancé

**Authentification & Sécurité** :
- 🔐 Keycloak 26 (Identity Provider)
- 🎫 JWT Tokens
- 🔑 OAuth2

**Bases de données** :
- 🐘 PostgreSQL 15 (8 bases dédiées)

**Stockage** :
- 📦 MinIO (Object Storage S3-compatible)

**IA / NLP** :
- 🤖 Ollama (LLM local)
- 🧠 Mistral 7B
- 📝 Apache PDFBox (parsing CV)
- 🔍 NLP custom (détection profils, skills)

**Infrastructure** :
- 🐳 Docker + Docker Compose
- 📡 Apache Kafka + Zookeeper
- 🔍 Elasticsearch

---

## 📁 Structure du projet

```
recruitai-platform/
├── recruitment-platform/          # Backend Spring Boot
│   ├── api-gateway/              # API Gateway (8000)
│   ├── user-service/             # Gestion utilisateurs (8081)
│   ├── cv-service/               # Gestion CV (8082)
│   ├── job-service/              # Gestion offres (8083)
│   ├── matching-service/         # Matching IA (8084)
│   ├── notification-service/     # Notifications (8085)
│   ├── analytics-service/        # Analytics (8086)
│   ├── chatbot-service/          # Chatbot IA (8087)
│   └── docker-compose.yml        # Infrastructure
│
└── frontend/                      # Frontend Angular
    ├── src/
    │   ├── app/
    │   │   ├── core/             # Services, intercepteurs
    │   │   ├── features/         # Modules fonctionnels
    │   │   │   ├── auth/         # Login, register, OTP
    │   │   │   ├── candidate/    # Profil candidat
    │   │   │   ├── recruiter/    # Profil recruteur
    │   │   │   ├── admin/        # Profil admin
    │   │   │   └── chatbot/      # Chatbot IA
    │   │   └── shared/           # Composants partagés
    │   └── environments/         # Configurations
    └── angular.json
```

---

## 🚀 Installation

### Prérequis

- ☕ **Java 17+** (`java -version`)
- 📦 **Maven 3.8+**
- 🟢 **Node.js 18+** + **npm**
- 🐳 **Docker Desktop**
- 🤖 **Ollama** (pour le chatbot IA)

### 🐳 Étape 1 : Lancer l'infrastructure

```bash
cd recruitment-platform
docker-compose up -d
```

Cela démarre :
- PostgreSQL (5432)
- Keycloak (8080)
- Kafka + Zookeeper
- MinIO (9000, 9001)
- Elasticsearch (9200)

### ☕ Étape 2 : Lancer les microservices

Dans l'IDE (Spring Tool Suite / IntelliJ), lancez **dans l'ordre** :

1. `api-gateway` → port 8000
2. `user-service` → port 8081
3. `cv-service` → port 8082
4. `job-service` → port 8083
5. `matching-service` → port 8084
6. `notification-service` → port 8085
7. `analytics-service` → port 8086
8. `chatbot-service` → port 8087

### 🤖 Étape 3 : Installer Ollama (Chatbot)

```bash
# Télécharger Ollama : https://ollama.com
# Puis installer le modèle Mistral
ollama pull mistral
```

### 🅰️ Étape 4 : Lancer le Frontend

```bash
cd frontend
npm install
ng serve
```

L'application sera accessible sur : **http://localhost:4200**

### 🔐 Étape 5 : Configurer Keycloak

1. Aller sur **http://localhost:8080**
2. Login : `admin` / `admin`
3. Créer un realm `recruitment`
4. Créer un client `recruitment-frontend`
5. Importer le fichier `keycloak-realm.json` (si disponible)

---

## 👤 Comptes de test

| Rôle | Username | Password |
|------|----------|----------|
| Admin | `admin1` | `Test1234!` |
| Recruteur | `recruteur1` | `Test1234!` |
| Candidat | `candidat1` | `Test1234!` |

---

## 📸 Captures d'écran

### 🏠 Page d'accueil
*[À ajouter]*

### 📊 Dashboard Candidat
*[À ajouter]*

### 💼 Liste des offres avec scores IA
*[À ajouter]*

### 🤖 Chatbot intelligent
*[À ajouter]*

### 🏢 Dashboard Recruteur
*[À ajouter]*

### ⚙️ Panel Administration
*[À ajouter]*

---

## 📊 Démonstration

### Workflow Candidat

1. 📝 Inscription avec OTP email
2. 📄 Upload du CV (PDF)
3. 🔍 Parcourir les offres avec scores IA
4. ✅ Postuler en un clic
5. 📧 Recevoir une notification email
6. 💬 Discuter avec le chatbot IA

### Workflow Recruteur

1. 🔐 Connexion
2. ➕ Créer une offre d'emploi
3. 👥 Voir les candidats avec scores triés
4. 🔍 Analyser les détails IA
5. ✅ Accepter ou ❌ Refuser
6. 📧 Notification email automatique au candidat

---

## 🎓 Apport académique

### Innovation par rapport à l'état de l'art

| Approche | Notre solution |
|----------|----------------|
| TF-IDF (basique) | ✅ **Multi-critères pondérés** |
| BERT (lourd, GPU) | ✅ **Sans GPU, déployable** |
| LLM payant (GPT-4) | ✅ **Ollama local, gratuit** |
| Boîte noire | ✅ **Explicabilité (XAI)** |
| Monolithique | ✅ **Microservices + Kafka** |

### Articles de référence étudiés

1. Warusawithana et al. (2023) - TF-IDF + Cosine
2. Resume Classification SVM (2023) - 96% accuracy
3. CareerBERT (2025) - Transformers + ESCO
4. ConFit v2 (2025) - LLM + HyDe

---

## 📝 License

Ce projet est sous licence **MIT** - voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

## 👨‍💻 Auteur

**EL MOUDEN ABDELJALIL**
- 📧 Email : hind_elmouden@um5.ac.ma
- 🎓 Master en Génie Logiciel
- 📅 Projet de Fin d'Études - 2025/2026

---

## 🙏 Remerciements

- 🎓 Encadrante académique : *[À compléter]*
- 🏫 Université : *[À compléter]*
- 🌟 Tous ceux qui ont contribué à ce projet

---

<div align="center">

**⭐ Si ce projet vous plaît, n'hésitez pas à laisser une étoile ! ⭐**

Développé avec ❤️ par EL MOUDEN ABDELJALIL

</div>
