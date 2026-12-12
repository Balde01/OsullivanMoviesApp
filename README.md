<div align="center">
  <img src="docs/identite-visuelle/logo-osullivanmoviesapp.png" alt="Logo OsullivanMoviesApp" width="112" />
  <h1>OsullivanMoviesApp</h1>
  <p><strong>Explorer le cinéma, découvrir des films et tester ses connaissances.</strong></p>
  <p>Application Android native développée en Java dans le cadre d'un DEC en Techniques de l'informatique, puis enrichie de tests unitaires.</p>
  <p>
    <img src="https://img.shields.io/badge/Java-17-ED8B00" alt="Java 17" />
    <img src="https://img.shields.io/badge/Android-API%2026%2B-3DDC84" alt="Android API 26 et plus" />
    <img src="https://img.shields.io/badge/Retrofit-2.11-168B76" alt="Retrofit 2.11" />
    <img src="https://img.shields.io/badge/SQLite-Persistence-003B57" alt="SQLite" />
    <img src="https://img.shields.io/badge/Tests-61%20cas-5964A7" alt="61 cas de test unitaires" />
  </p>
  <p><a href="#démonstrations">Démonstrations</a> · <a href="#architecture">Architecture</a> · <a href="#tests-et-qualité">Tests</a> · <a href="#installation">Installation</a></p>
</div>

## Présentation

OsullivanMoviesApp permet à un utilisateur de créer un compte local, de parcourir un catalogue de films alimenté par l'API REST de The Movie Database (TMDB), de consulter les fiches détaillées et de participer à un quiz cinéma. Le projet met l'accent sur la séparation des responsabilités, la gestion des données et la validation de la logique métier dans une application mobile native.

## Démonstrations

Les animations ci-dessous sont issues de l'application exécutée sur un émulateur Android.

<table>
  <tr>
    <td align="center" width="50%"><strong>Authentification</strong><br/><sub>Connexion, inscription et validation des identifiants</sub></td>
    <td align="center" width="50%"><strong>Catalogue de films</strong><br/><sub>Carrousel, grille, genres et fiches détaillées</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/demo/authentication.gif" alt="Démarrage, connexion et inscription avec validation des identifiants" width="240" /></td>
    <td align="center"><img src="docs/demo/movie-catalog.gif" alt="Navigation dans le catalogue et consultation d'un film" width="240" /></td>
  </tr>
  <tr>
    <td align="center" width="50%"><strong>Quiz cinéma</strong><br/><sub>Validation, correction et résultat final</sub></td>
    <td align="center" width="50%"><strong>Contact</strong><br/><sub>Carte, composeur téléphonique et messagerie</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/demo/quiz.gif" alt="Quiz de cinq questions avec correction et score final" width="240" /></td>
    <td align="center"><img src="docs/demo/contact.gif" alt="Écran de contact avec carte et ouverture des applications Android" width="240" /></td>
  </tr>
</table>

## Fonctionnalités

| Module | Fonctionnalités |
| --- | --- |
| **Authentification** | Inscription, connexion, validation des identifiants, hachage BCrypt, stockage local et gestion de session. |
| **Catalogue** | Récupération des films via TMDB, filtrage par genre, jusqu'à 20 films par sélection, navigation en carrousel ou en grille. |
| **Fiches de films** | Consultation des informations détaillées d'un film et chargement des affiches. |
| **Quiz cinéma** | Cinq questions sélectionnées aléatoirement, mélange des choix, correction immédiate, progression et calcul du score. |
| **Contact** | Carte Google Maps intégrée, ouverture du composeur téléphonique, de la messagerie SMS et de Google Maps via les intents Android. |
| **Interface** | Thème Material, écran de lancement animé, gestion des états de chargement et des erreurs, publicités interstitielles de démonstration. |

## Architecture

Le code est organisé par responsabilité. Les activités Android assurent l'affichage et les interactions ; les services et les modèles portent les règles métier, tandis que les packages de données isolent les accès à SQLite et à l'API distante.

```mermaid
flowchart LR
    U[Utilisateur] --> V[Activités Android]
    V --> A[AuthService]
    A --> R[UtilisateurRepository]
    R --> DB[(SQLite)]
    A --> P[Validation et BCrypt]
    V --> S[SessionManager]
    S --> SP[(SharedPreferences)]
    V --> F[FilmApi / Retrofit]
    F --> T[API REST TMDB]
    V --> Q[QuizService]
    Q --> M[Quiz et Question]
    V --> G[Google Maps / Intents Android]
```

Les connexions représentent les principales interactions fonctionnelles, et non un diagramme exhaustif des dépendances entre classes.

### Organisation du code

| Package | Responsabilité |
| --- | --- |
| [`Model`](app/app/src/main/java/com/example/osullivanmoviesapp/Model/) | Modèles métier, données des films et état du quiz. |
| [`Service`](app/app/src/main/java/com/example/osullivanmoviesapp/Service/) | Authentification et création des quiz. |
| [`Database`](app/app/src/main/java/com/example/osullivanmoviesapp/Database/) | Persistance des utilisateurs avec `SQLiteOpenHelper` et le repository. |
| [`Api`](app/app/src/main/java/com/example/osullivanmoviesapp/Api/) | Contrat REST et configuration du client Retrofit. |
| [`View`](app/app/src/main/java/com/example/osullivanmoviesapp/View/) | Activités Android et interactions utilisateur. |
| [`Adapter`](app/app/src/main/java/com/example/osullivanmoviesapp/Adapter/) | Adaptation des données du catalogue pour `RecyclerView`. |
| [`Util`](app/app/src/main/java/com/example/osullivanmoviesapp/Util/) | Validation, hachage, session et utilitaires d'interface. |

### Choix techniques

- **Authentification locale :** `AuthService` centralise les validations et utilise un repository pour accéder aux comptes. Les mots de passe sont conservés sous forme de hachages BCrypt, et non en clair. Une contrainte d'unicité protège le nom d'utilisateur dans SQLite.
- **Accès réseau :** Retrofit et OkHttp encapsulent les appels HTTP à TMDB ; Gson assure la désérialisation JSON et Glide le chargement des images. Les appels du catalogue sont asynchrones, avec gestion du chargement, des échecs et de l'annulation des requêtes devenues obsolètes.
- **Logique métier :** `Question` et `Quiz` valident leurs invariants, protègent leurs collections par copie défensive et contrôlent les transitions d'état. Ces modèles sont indépendants du framework Android et peuvent être testés sur la JVM.
- **Session :** `SharedPreferences` conserve les informations de session nécessaires à l'interface. Il s'agit d'une authentification locale, sans serveur d'identité distant.

## Technologies

| Domaine | Outils |
| --- | --- |
| Développement | Java 17, Android SDK, XML, Android Studio |
| Interface | Material Components, RecyclerView, Glide |
| Réseau | Retrofit 2.11, OkHttp, Gson, API REST TMDB |
| Persistance | SQLite, SQLiteOpenHelper, SharedPreferences |
| Sécurité | jBCrypt |
| Services Android | Google Maps SDK, Google Mobile Ads, intents |
| Qualité | JUnit 4, Mockito, Spotless, Google Java Format |
| Build et conception | Gradle 8.0, Android Gradle Plugin 8.1.3, PlantUML |

## Tests et qualité

La suite comprend **61 cas de test unitaires répartis dans cinq classes**. Les tests vérifient les comportements métier sur la JVM, sans nécessiter d'émulateur Android. Le repository des utilisateurs est simulé avec Mockito pour isoler `AuthService` de SQLite.

| Classe | Cas | Comportements vérifiés |
| --- | ---: | --- |
| [`DefaultCredentialPolicyTest`](app/app/src/test/java/com/example/osullivanmoviesapp/Util/DefaultCredentialPolicyTest.java) | 19 | Règles de validation des identifiants, cas limites et entrées nulles. |
| [`BcryptPasswordHasherTest`](app/app/src/test/java/com/example/osullivanmoviesapp/Util/BcryptPasswordHasherTest.java) | 6 | Hachage, vérification des mots de passe et génération de hachages distincts. |
| [`AuthServiceTest`](app/app/src/test/java/com/example/osullivanmoviesapp/Service/AuthServiceTest.java) | 11 | Inscription, connexion, erreurs et interactions avec le repository. |
| [`QuestionTest`](app/app/src/test/java/com/example/osullivanmoviesapp/Model/QuestionTest.java) | 10 | Validité des choix, indices de réponse, immuabilité et copie défensive. |
| [`QuizTest`](app/app/src/test/java/com/example/osullivanmoviesapp/Model/QuizTest.java) | 15 | Score, progression, exceptions, fin du quiz et protection des collections. |
| **Total** | **61** | |

Depuis le répertoire `app/` :

```powershell
# Windows
.\gradlew.bat testDebugUnitTest
.\gradlew.bat spotlessCheck
```

```bash
# Linux / macOS
./gradlew testDebugUnitTest
./gradlew spotlessCheck
```

Le rapport HTML des tests unitaires est généré dans `app/app/build/reports/tests/testDebugUnitTest/index.html` (chemin depuis la racine du dépôt).

Les tests instrumentés de l'interface et les tests d'intégration de SQLite et de Retrofit constituent les prochaines étapes ; ils ne sont pas inclus dans les 61 cas ci-dessus.

## Installation

### Prérequis

- Android Studio avec un JDK 17 configuré pour Gradle.
- Android SDK 34 et un émulateur ou appareil Android 8.0 (API 26) ou supérieur.
- Une clé API TMDB v3 pour le catalogue, ainsi qu'une clé Google Maps SDK for Android pour la carte.

### Configuration

Cloner le dépôt :

```bash
git clone https://github.com/Balde01/OsullivanMoviesApp.git
cd OsullivanMoviesApp
```

Ouvrir le dossier **`app/`** dans Android Studio (il contient le projet Gradle). Android Studio crée généralement le fichier `app/local.properties` lors de la configuration du SDK. Conserver la propriété `sdk.dir` existante et ajouter :

```properties
TMDB_TOKEN=VOTRE_CLE_API_TMDB_V3
MAPS_API_KEY=VOTRE_CLE_GOOGLE_MAPS
```

Malgré le nom `TMDB_TOKEN`, le client actuel utilise une clé API v3 via le paramètre HTTP `api_key`, et non un jeton Bearer. Ne pas versionner `local.properties` ni y copier de secrets destinés à un dépôt public. Les clés intégrées à une application Android compilée ne doivent pas être considérées comme secrètes ; restreindre les clés selon les possibilités du fournisseur.

Synchroniser Gradle, puis lancer la configuration `app` sur un appareil ou un émulateur. Une connexion Internet est nécessaire pour les fonctionnalités qui utilisent des services distants.

Pour construire l'APK de débogage depuis `app/` :

```powershell
.\gradlew.bat assembleDebug
```

Sur Linux ou macOS, utiliser `./gradlew assembleDebug`.

## Conception

Les documents de conception initiaux sont conservés dans [`docs/`](docs/). Les diagrammes PlantUML peuvent être ouverts ou modifiés à partir de leurs fichiers sources :

| Diagramme | Source |
| --- | --- |
| Cas d'utilisation | [`01-cas-utilisation.puml`](docs/uml/01-cas-utilisation.puml) |
| Classes | [`02-diagramme-classes.puml`](docs/uml/02-diagramme-classes.puml) |
| États de l'utilisateur | [`03-etats-utilisateur.puml`](docs/uml/03-etats-utilisateur.puml) |
| États du quiz | [`04-etats-quiz.puml`](docs/uml/04-etats-quiz.puml) |
| Activités du quiz | [`05-activites-quiz.puml`](docs/uml/05-activites-quiz.puml) |

Les [maquettes initiales](docs/maquettes/) retracent la phase de conception visuelle ; les GIF présentent l'application implémentée.

## Évolutions prévues

- [x] Fonctionnalités principales et logique métier.
- [x] Suite de tests unitaires JUnit et Mockito.
- [ ] Tests instrumentés de l'interface avec Espresso.
- [ ] Tests d'intégration de la persistance SQLite et du client Retrofit.
- [ ] Automatisation des vérifications de build, de formatage et des tests dans une CI.

## Auteur et crédits

Développé par **Abdourahamane Baldé** — [GitHub](https://github.com/Balde01).

Projet réalisé dans le cadre du DEC en Techniques de l'informatique au Collège O'Sullivan de Québec.

Les données et affiches des films proviennent de [The Movie Database (TMDB)](https://www.themoviedb.org/). This product uses the TMDB API but is not endorsed or certified by TMDB. La cartographie repose sur Google Maps SDK for Android.
