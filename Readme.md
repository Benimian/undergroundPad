# undergroundPad 📓

> Application de gestion numérique du cahier de texte avec génération de fiche de suivi pédagogique.

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-17-blue?style=for-the-badge)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=for-the-badge&logo=mysql)
![Maven](https://img.shields.io/badge/Maven-3.8+-red?style=for-the-badge&logo=apache-maven)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

---

## 📸 Aperçu

| Splash Screen | Login | Dashboard Chef |
|---|---|---|
| Particules + Typewriter | Illustration + Shake | Graphiques interactifs |

---

## ✨ Fonctionnalités

- 🔐 **Authentification** par rôle (Chef, Enseignant, Responsable) + Google OAuth2
- 📊 **Dashboard** avec graphiques interactifs JFreeChart
- 🔔 **Notifications** en temps réel (badge rouge, polling 30s)
- 📅 **Calendrier** mensuel des séances colorées par matière
- 📄 **Génération PDF** fiche de suivi pédagogique
- 📧 **Envoi email** automatique via Gmail (SMTP)
- 🎯 **Progression** par cours avec barres animées
- 🔐 **Logs d'audit** — traçabilité de toutes les actions
- 🌐 **API REST** accessible depuis navigateur (http://localhost:4567)
- 💾 **Mode hors-ligne** — bascule SQLite si MySQL inaccessible
- 🎨 **Dark theme** bleu nuit avec animations fluides

---

## 👥 Rôles et accès

| Rôle | Fonctionnalités |
|------|----------------|
| **Chef de département** | Gestion utilisateurs, assignation cours, stats globales, email, PDF |
| **Enseignant** | Ajout/modification séances, historique, calendrier |
| **Responsable de classe** | Validation/rejet séances, cahier de texte, avancement |

---

## 🚀 Installation et lancement

### Prérequis

| Outil | Version | Téléchargement |
|-------|---------|----------------|
| Java JDK | 21+ | https://www.oracle.com/java/technologies/downloads/ |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| XAMPP | Dernière | https://www.apachefriends.org/fr/index.html |
| Git | Dernière | https://git-scm.com/downloads |

---

### 🍎 Installation sur macOS

```bash
# 1. Cloner le projet
git clone https://github.com/VOTRE_USERNAME/undergroundPad.git
cd undergroundPad

# 2. Démarrer XAMPP et activer MySQL
# Ouvrir XAMPP → cliquer "Start" sur MySQL

# 3. Importer la base de données
mysql -u root < src/main/resources/db/schema.sql

# 4. Lancer l'application
mvn clean javafx:run
```

---

### 🪟 Installation sur Windows

```cmd
:: 1. Cloner le projet
git clone https://github.com/VOTRE_USERNAME/undergroundPad.git
cd undergroundPad

:: 2. Démarrer XAMPP
:: Ouvrir XAMPP Control Panel → cliquer "Start" sur MySQL

:: 3. Importer la base de données
:: Option A — via terminal
mysql -u root < src\main\resources\db\schema.sql

:: Option B — via phpMyAdmin
:: Ouvrir http://localhost/phpmyadmin
:: Cliquer "Importer" → choisir le fichier schema.sql → Exécuter

:: 4. Lancer l'application
mvn clean javafx:run
```

---

### 🐧 Installation sur Linux

```bash
# 1. Cloner le projet
git clone https://github.com/VOTRE_USERNAME/undergroundPad.git
cd undergroundPad

# 2. Installer MySQL
sudo apt install mysql-server

# 3. Importer la base
mysql -u root -p < src/main/resources/db/schema.sql

# 4. Lancer
mvn clean javafx:run
```

---

## ⚙️ Configuration

### Base de données
Dans `src/main/java/com/esitec/undergroundpad/dao/DatabaseManager.java` :
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/undergroundpad...";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASS = ""; // Votre mot de passe XAMPP
```

### Email Gmail
Dans `src/main/java/com/esitec/undergroundpad/service/EmailService.java` :
```java
private static final String FROM_EMAIL    = "votre@gmail.com";
private static final String FROM_PASSWORD = "votre_app_password"; // Mot de passe d'application Google
```

> ⚠️ Pour obtenir un mot de passe d'application Gmail : https://myaccount.google.com/apppasswords

### Google OAuth2
Dans `src/main/java/com/esitec/undergroundpad/service/GoogleAuthService.java` :
```java
private static final String CLIENT_ID     = "votre_client_id.apps.googleusercontent.com";
private static final String CLIENT_SECRET = "votre_client_secret";
```

---

## 👤 Comptes par défaut

| Email | Mot de passe | Rôle |
|-------|-------------|------|
| admin@undergroundpad.com | admin123 | Chef de département |
| mamadou@ugpad.com | prof123 | Enseignant |
| fatou@ugpad.com | prof123 | Enseignant |
| aminata@ugpad.com | resp123 | Responsable (L1) |
| ousmane@ugpad.com | resp123 | Responsable (L2) |

---

## 🌐 API REST

Après connexion, accessible sur **http://localhost:4567**

| Endpoint | Méthode | Description |
|----------|---------|-------------|
| `/` | GET | Dashboard web |
| `/api/stats` | GET | Statistiques globales |
| `/api/cours` | GET | Liste des cours |
| `/api/seances` | GET | Liste des séances |

---

## 🏗️ Architecture src/
├── model/        → Entités (Utilisateur, Cours, Séance, AuditLog...)
├── view/         → Interfaces JavaFX (Dashboard, Login, Calendrier...)
├── controller/   → Logique métier (Chef, Enseignant, Responsable)
├── dao/          → Accès données (MySQL + SQLite fallback)
├── service/      → Auth, Email, Notifications, REST API
└── util/         → PDF, Charts, Skeleton, Ripple, StatusBar... ### Pattern POO appliqué Utilisateur (abstract)
├── Chef          → getDashboardTitle()
├── Enseignant    → getDashboardTitle()
└── ResponsableClasse → getDashboardTitle() ---

## 🛠️ Stack technique

| Technologie | Usage | Version |
|-------------|-------|---------|
| Java | Langage principal | 21 |
| JavaFX | Interface graphique | 17.0.11 |
| MySQL | Base de données principale | 8.x |
| SQLite | Fallback hors-ligne | 3.45 |
| iText | Génération PDF | 5.5.13 |
| JFreeChart | Graphiques interactifs | 1.5.4 |
| JavaMail | Envoi emails SMTP | 1.6.2 |
| Spark Java | API REST | 2.9.4 |
| Google OAuth2 | Authentification Google | 1.34.1 |
| Maven | Gestion dépendances | 3.8+ |

---

## 📦 Livrables

- ✅ Application fonctionnelle exécutable
- ✅ Code source propre et commenté (47 fichiers, ~8000 lignes)
- ✅ README.md complet
- ✅ Script SQL d'initialisation

---

## 👨‍💻 Équipe

Projet réalisé dans le cadre du cours **POO Java** — ESITEC 2026

---

*© 2026 undergroundPad — ESITEC Dakar*
