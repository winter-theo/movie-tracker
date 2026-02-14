# Tracker de Films et Séries

Application JavaFX de gestion de films et séries avec base de données PostgreSQL.

## Prérequis

- Java 21+
- Maven 3.x
- Compte Neon PostgreSQL

## Installation

1. Cloner le projet
2. Configurer la base de données dans `src/main/java/com/tracker/service/ApiClient.java` :
```java
private static final String DB_URL = "jdbc:postgresql://VOTRE-HOST:5432/neondb";
private static final String DB_USER = "VOTRE-USER";
private static final String DB_PASSWORD = "VOTRE-PASSWORD";
```

3. Initialiser la base de données avec `database_init.sql`
4. Compiler : `mvn clean install`
5. Lancer : `mvn javafx:run`

## Configurer la base de donnée
### Note : C'est au besoin, le projet utilise ma db actuellement 


1. Configurer la base de données dans `src/main/java/com/tracker/service/ApiClient.java` :
```java
private static final String DB_URL = "jdbc:postgresql://VOTRE-HOST:5432/neondb";
private static final String DB_USER = "VOTRE-USER";
private static final String DB_PASSWORD = "VOTRE-PASSWORD";
```

2. Initialiser la base de données en collant le fichier `database_init.sql`dans la partie ` SQL Editor ` de votre projet Neon.

## Structure
```
src/main/java/com/tracker/
├── MainApp.java
├── controller/    # Controllers JavaFX
├── model/         # Entités métier
├── service/       # ApiClient, ApiService
└── util/          # Utilitaires

src/main/resources/com/tracker/
├── view/          # Fichiers FXML
└── css/           # Styles
```

## Fonctionnalités

- CRUD complet (films et séries)
- Recherche et filtres
- Notation (0-5 étoiles)
- Suivi de progression des séries
- Watchlist
- Statistiques

## Technologies

- JavaFX 21
- PostgreSQL (Neon)
- HikariCP
- Maven

## Base de données

Tables : `genres`, `contenus`, `progression_series`

Architecture MVC avec séparation FXML/Controller.