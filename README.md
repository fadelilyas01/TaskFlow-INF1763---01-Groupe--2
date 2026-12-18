# INF1763 — Techniques et outils professionnels de développement logiciel
## Mini-Projet 3 : TaskFlow v1.2.0 (Gestionnaire de tâches en console)

**Université du Québec en Outaouais (UQO)**  
**Département d'informatique et d'ingénierie**  
**Session :** Automne 2026  
**Groupe :** Groupe 2  

---

### Membres de l'équipe

| Membre | Identifiant GitHub | Rôle | Contributions & User Stories |
| :--- | :--- | :--- | :--- |
| **Ilyas Fadel** | [`fadelilyas01`](https://github.com/fadelilyas01) | Lead Développeur / Persistance & CI | **US-07**, **US-08**, **US-11*** (PRs [#14](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/14), [#15](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/15), [#16](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/16)), MP2/MP3 ([#44](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/44), [#46](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/46), [#66](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/66), [#67](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/67)) |
| **Souleymane Traoré** | [`TSouleymane`](https://github.com/TSouleymane) | Développeur / Création, Config & Docker | **US-01**, **US-03**, **US-12*** (PRs [#17](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/17), [#18](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/18), [#19](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/19)), MP2/MP3 ([#47](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/47), [#74](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/74), [#78](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/78), [#79](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/79)) |
| **Djela** | [`Djela7`](https://github.com/Djela7) | Développeur / Statuts, Export & Rapports | **US-02**, **US-04**, **US-12*** (PRs [#19](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/19), [#20](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/20), [#21](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/21)), **US-13/14**, **US-15** ([#50](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/50), [#69](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/69), [#70](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/70)) |
| **Alpha** | [`ygseven`](https://github.com/ygseven) | Développeur / Édition, Tests & Docker | **US-05**, **US-06**, **US-11*** (PRs [#16](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/16), [#22](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/22), [#23](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/23)), MP2/MP3 ([#48](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/48), [#72](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/72), [#73](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/73)) |
| **Serigne Fallou** | [`serignefalloud079`](https://github.com/serignefalloud079) | Développeur / Rechargement, Tests & CD | **US-09**, **US-10** (PRs [#24](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/24), [#25](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/25)), MP2/MP3 ([#42](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/42), [#43](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/43), [#64](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/64), [#76](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/76)) |

> *\* Travail en binôme : les récits **US-11** (PR #16, `fadelilyas01` & `ygseven`) et **US-12** (PR #19, `TSouleymane` & `Djela7`) ont été réalisés en collaboration, ce qui explique leur présence chez les deux co-auteurs.*

---

### Présentation du projet
TaskFlow est une application en ligne de commande développée en Java (**JDK 17+**, construite avec **Maven Wrapper**) dans le cadre du cours INF1763. L'application permet la gestion de tâches de soutien technique, assure la persistance locale au format CSV (`data/taches.csv`), l'exportation au format Excel (`.xlsx` via Apache POI) et la journalisation applicative dans `logs/taskflow.log` (SLF4J + Logback).

La version **v1.2.0** (Mini-Projet 3) prolonge les versions `v1.0.0` et `v1.1.0` avec :
* Refactoring complet du code (R1 à R6 : séparation CSV, constantes, extraction de méthodes, vue console `VueConsole`, renommage explicite, déduplication).
* Construction standardisée Maven + Maven Wrapper (`mvnw` / `mvnw.cmd`) et packaging Fat-JAR autonome (`maven-shade-plugin`).
* **US-13 / US-14** : Exportation des tâches en classeur Excel `.xlsx` (`ExporteurExcel` via Apache POI) avec gestion des cas limites (liste vide, dossier inexistant) et neutralisation des formules (CWE-1236).
* **US-15** : Calcul du résumé des tâches et simulation d'envoi de rapport (`ServiceRapports`, option `11` ou `r`) avec configuration multi-environnements (`dev`, `test`, `prod`), ordre de priorité strict (`-D` > env > `application-<env>.properties` > `application.properties`) et masquage des secrets (`ConfigurationTaskFlow`).
* Suite de **63 tests unitaires JUnit 5** + mesure de couverture **JaCoCo** (`target/site/jacoco/`).
* Pipeline CI/CD **GitHub Actions** (`.github/workflows/ci.yml`) avec publication continue d'images Docker sur **GitHub Container Registry (GHCR)** (`ghcr.io/fadelilyas01/taskflow`) et exécution conteneurisée **Docker / Docker Compose** (`Dockerfile`, `Dockerfile.cd`, `compose.yaml`, `.env.example`).
* Journalisation standardisée SLF4J/Logback dans `logs/taskflow.log` avec redirection des appels Log4j d'Apache POI (`log4j-to-slf4j`), sans exposition de données personnelles ni pollution de la console.
* **Documentation complète** : [docs/Documentation_TaskFlow.docx](docs/Documentation_TaskFlow.docx).

---

### Matrice des 15 User Stories (v1.0.0 à v1.2.0)

| Réf | Intitulé de la User Story | Version | Priorité | Estimation | Statut | Pull Request |
| :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| **US-01** | Ajouter une tâche avec seulement un titre | v1.0.0 | Normale | 2 SP | Validé | [PR #17](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/17) |
| **US-02** | Ajouter une tâche en choisissant la priorité (`Basse`, `Normale`, `Élevée`) | v1.0.0 | Normale | 2 SP | Validé | [PR #20](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/20) |
| **US-03** | Ajouter une tâche avec une échéance (`AAAA-MM-JJ`) | v1.0.0 | Normale | 2 SP | Validé | [PR #18](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/18) |
| **US-04** | Marquer une tâche comme terminée | v1.0.0 | Élevée | 2 SP | Validé | [PR #21](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/21) |
| **US-05** | Modifier la priorité d'une tâche existante | v1.0.0 | Normale | 2 SP | Validé | [PR #22](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/22) |
| **US-06** | Attribuer ou modifier l'échéance d'une tâche existante | v1.0.0 | Normale | 3 SP | Validé | [PR #23](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/23) |
| **US-07** | Retirer l'échéance d'une tâche existante | v1.0.0 | Basse | 1 SP | Validé | [PR #14](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/14) |
| **US-08** | Sauvegarde explicite des données dans un fichier local | v1.0.0 | Élevée | 3 SP | Validé | [PR #15](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/15) |
| **US-09** | Rechargement automatique au démarrage | v1.0.0 | Élevée | 3 SP | Validé | [PR #24](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/24) |
| **US-10** | Continuité et unicité des identifiants après rechargement | v1.0.0 | Normale | 2 SP | Validé | [PR #25](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/25) |
| **US-11** | Détection et gestion d'un fichier corrompu ou illisible *(binôme)* | v1.0.0 | Normale | 3 SP | Validé | [PR #16](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/16) |
| **US-12** | Signalement des échecs d'écriture lors de la sauvegarde *(binôme)* | v1.0.0 | Normale | 2 SP | Validé | [PR #19](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/19) |
| **US-13** | Exporter la liste des tâches vers un classeur Excel (`.xlsx` via Apache POI) | v1.1.0 | Élevée | 3 SP | Validé | [PR #50](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/50) |
| **US-14** | Gestion des cas limites et erreurs d'exportation Excel (liste vide, dossier inexistant) | v1.1.0 | Normale | 2 SP | Validé | [PR #50](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/50) |
| **US-15** | Produire un résumé quotidien des tâches et simuler son envoi au service de rapports (clé masquée) | v1.2.0 | Élevée | 3 SP | Validé | [PR #69](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/69) |

---

### Structure du projet

```text
TaskFlow-INF1763---01-Groupe--2/
├── .github/
│   └── workflows/
│       └── ci.yml                          # Pipeline CI/CD GitHub Actions (jobs build et publier)
├── .mvn/                                   # Configuration du Maven Wrapper
├── data/
│   ├── taches.csv                          # Fichier CSV contenant les tâches persistées (RFC 4180)
│   └── fichier_invalide.csv                # Jeu de test pour la détection d'erreurs (US-11)
├── docs/
│   ├── Documentation_TaskFlow.docx         # Documentation générale complète v1.2.0 (Word illustré)
│   ├── build.md                            # Architecture Maven, dépendances, Fat-JAR et pont Log4j
│   ├── docker.md                           # Guide détaillé Docker et Docker Compose
│   ├── organisation.md                     # Rôles de l'équipe et méthodologie Git
│   ├── refactoring.md                      # Documentation des refactorings R1 à R6
│   └── verification.md                     # Protocoles de tests et vérifications v1.0.0 / v1.1.0
├── src/
│   ├── main/
│   │   ├── java/ca/inf1763/taskflow/
│   │   │   ├── ConfigurationTaskFlow.java  # Configuration multi-environnements et gestion des secrets
│   │   │   ├── ExporteurExcel.java         # Exportation Excel .xlsx via Apache POI (US-13/14)
│   │   │   ├── FichierCorrompuException.java
│   │   │   ├── GestionnaireFichier.java    # Lecture et écriture fichier CSV
│   │   │   ├── GestionnaireTaches.java     # Collection métier des tâches en mémoire
│   │   │   ├── Main.java                   # Point d'entrée, configuration et boucle de menu
│   │   │   ├── SaisieUtilisateur.java      # Interactions et validations console
│   │   │   ├── ServiceRapports.java        # Résumé quotidien et envoi simulé avec clé masquée (US-15)
│   │   │   ├── Tache.java                  # Entité métier Tâche (priorité, statut, retard)
│   │   │   ├── TaskCsvSerializer.java      # Sérialisation/désérialisation CSV (RFC 4180)
│   │   │   └── VueConsole.java             # Affichage console dédié (menus, tableaux, messages)
│   │   └── resources/
│   │       ├── application.properties      # Configuration de base commune
│   │       ├── application-dev.properties  # Surcharges environnement dev
│   │       ├── application-test.properties # Surcharges environnement test
│   │       ├── application-prod.properties # Surcharges environnement prod
│   │       └── logback.xml                 # Configuration Logback (fichier logs/taskflow.log)
│   └── test/
│       └── java/ca/inf1763/taskflow/       # 9 classes de tests JUnit 5 (63 tests unitaires)
├── verification/                           # Scénarios de non-régression (.in/.out) et scripts
├── .dockerignore                           # Exclusions de build Docker (sans .env ni .git)
├── .env.example                            # Modèle versionné des variables d'environnement (sans secret)
├── compose.yaml                            # Orchestration Docker Compose (service interactif + volume)
├── Dockerfile                              # Image runtime JRE 17 copiant target/taskflow-1.2.0.jar
├── Dockerfile.cd                           # Image runtime CD utilisée par GitHub Actions (GHCR)
├── mvnw / mvnw.cmd                         # Maven Wrapper (aucune installation globale de Maven requise)
├── pom.xml                                 # Descripteur Maven (JUnit 5, JaCoCo, Shade, POI, Logback)
└── README.md                               # Documentation générale du projet
```

---

### Instructions de compilation et d'exécution

#### Prérequis
* Java Development Kit (JDK) **17 ou version supérieure**.
* Terminal configuré en UTF-8.
* Aucune installation préalable de Maven n'est nécessaire grâce au Maven Wrapper (`mvnw` / `mvnw.cmd`).

#### Construction du Fat-JAR exécutable
Depuis la racine du projet :
```powershell
# Windows
.\mvnw.cmd clean package
```
```bash
# Linux / macOS
./mvnw clean package
```

#### Exécution
```bash
APP_ENV=dev RAPPORTS_CLE=votre_cle_locale java -jar target/taskflow-1.2.0.jar
```

#### Tests unitaires et couverture JaCoCo
```powershell
.\mvnw.cmd clean verify
```
Le rapport de couverture HTML est généré dans `target/site/jacoco/index.html`.

#### Exécution avec Docker Compose
```bash
cp .env.example .env
./mvnw -B clean package
docker compose run --rm taskflow
```

#### Vérifications automatisées (Windows)
```powershell
.\verification\rejouer.ps1
.\verification\tester_journalisation.ps1
```

---

### Interface et menu de l'application

Au lancement, le programme charge automatiquement les données depuis `data/taches.csv` (US-09) et affiche le menu interactif :

```text
Données rechargées avec succès : 9 tâche(s) présente(s).
=== Résumé des tâches rechargées ===
À faire   : 2
En cours  : 2
Terminées : 5
Total     : 9
=== TaskFlow démarré avec succès ===

----------------- Menu TaskFlow -----------------
 1. Ajouter une tâche (titre seul)
 2. Ajouter une tâche (avec priorité)
 3. Ajouter une tâche (avec échéance)
 4. Afficher la liste des tâches
 5. Marquer une tâche comme terminée
 6. Modifier la priorité d'une tâche
 7. Modifier/attribuer l'échéance d'une tâche
 8. Retirer l'échéance d'une tâche
 9. Sauvegarder les tâches dans le fichier local
 0. Quitter
-------------------------------------------------
Choisissez une option (0-9) :
```
> **Note sur les options `10` / `e` (export Excel) et `11` / `r` (rapport US-15) :** pour préserver une sortie console strictement identique aux 6 scénarios de référence `v1.0.0` (non-régression vérifiée automatiquement dans le pipeline CI via `diff`), ces deux commandes ne modifient pas le texte affiché du menu `0-9`. Elles s'activent directement à l'invite du menu en saisissant `10` ou `e` (export Excel `.xlsx`) et `11` ou `r` (résumé quotidien et envoi simulé au service de rapports).

#### Exemple d'affichage tabulaire (Option 4)
```text
=========================================================================================
ID     | STATUT       | PRIORITÉ   | ÉCHÉANCE     | TITRE
-----------------------------------------------------------------------------------------
#1     | TERMINEE     | NORMALE    | 2026-10-05   | Ajouter une tâche (titre seul)
#2     | TERMINEE     | NORMALE    | 2026-10-06   | Ajouter une tâche (avec priorité)
#3     | TERMINEE     | NORMALE    | 2026-10-07   | Ajouter une tâche (avec échéance)
#4     | TERMINEE     | BASSE      | 2026-10-08   | Afficher la liste des tâches
#5     | TERMINEE     | ELEVEE     | 2026-10-09   | Marquer une tâche comme terminée
#6     | EN_COURS     | NORMALE    | 2026-10-20   | Modifier la priorité d'une tâche
#7     | EN_COURS     | NORMALE    | 2026-10-22   | Modifier/attribuer l'échéance d'une tâche
#8     | A_FAIRE      | BASSE      | -            | Retirer l'échéance d'une tâche
#9     | A_FAIRE      | ELEVEE     | 2026-10-25   | Sauvegarder les tâches dans le fichier local
=========================================================================================
Total : 9 tâche(s) répertoriée(s).
```

---

### Emplacement et format des fichiers (données, journal et exports)

Tous les chemins utilisés par TaskFlow sont **relatifs au répertoire courant depuis lequel la commande `java -jar` est lancée** :

1. **Fichier de données (`data/taches.csv`) :**
   * Format CSV conforme à la RFC 4180, encodé en UTF-8 : `id,titre,priorite,echeance,statut`.
   * *id* : entier positif unique ; *titre* : texte échappé si nécessaire ; *priorite* : `BASSE`, `NORMALE` ou `ELEVEE` ; *echeance* : `AAAA-MM-JJ` ou vide ; *statut* : `A_FAIRE`, `EN_COURS` ou `TERMINEE`.
   * Les fichiers générés par les versions `1.0.0` et `1.1.0` sont rechargés sans perte par la version `1.2.0`. Si le répertoire `data/` n'existe pas encore lors de la sauvegarde, il est créé automatiquement.
2. **Journal applicatif (`logs/taskflow.log`) :**
   * Configuré via `src/main/resources/logback.xml` (SLF4J + Logback), encodé en UTF-8.
   * Format d'une entrée : `AAAA-MM-JJ HH:mm:ss NIVEAU classe - message` (niveaux `INFO`, `WARN`, `ERROR`).
   * Le journal n'affiche rien dans la console utilisateur et ne consigne ni titres de tâches, ni mots de passe, ni chemins personnels.
3. **Exportation Excel (`data/taches.xlsx` par défaut) :**
   * Accessible depuis le menu en saisissant `10` ou `e`. L'utilisateur peut indiquer un chemin personnalisé ou appuyer sur Entrée pour utiliser `data/taches.xlsx`.
   * Contient une ligne d'en-tête en gras (`id`, `titre`, `priorite`, `echeance`, `statut`) suivie d'une ligne par tâche (cellule vide si la tâche n'a pas d'échéance).
   * **Liste vide :** si aucune tâche n'est présente, un classeur valide contenant uniquement la ligne d'en-tête est généré et l'application confirme `0` tâche exportée.
   * **Erreur d'export :** si le dossier cible n'existe pas ou si le fichier est verrouillé (ex. ouvert dans Excel sous Windows), un message d'erreur clair est affiché, l'incident est journalisé en `ERROR` et aucun succès n'est annoncé.

---

### Versions, livrables et limites connues (v1.2.0)

* **Version actuelle (`v1.2.0` — Mini-Projet 3) :**
  * **Étiquette Git :** [`v1.2.0`](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/releases/tag/v1.2.0) (Fat-JAR `target/taskflow-1.2.0.jar` construit via `./mvnw -B clean verify`).
  * **Image Docker publique (GHCR) :** [`ghcr.io/fadelilyas01/taskflow:1.2.0`](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pkgs/container/taskflow) (avec version précédente `1.2.0-SNAPSHOT` disponible pour le retour arrière).
  * **Release précédente (`v1.1.0` — Mini-Projet 2) :** [TaskFlow v1.1.0](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/releases/tag/v1.1.0).
* **Limites connues :**
  * Les chemins par défaut (`data/taches.csv`, `logs/taskflow.log`, `data/taches.xlsx`) sont relatifs au répertoire courant, mais les emplacements des données et des exports sont configurables sans recompiler via `TASKFLOW_DONNEES` et `TASKFLOW_EXPORTS`.
  * Les options d'export Excel (`10` ou `e`) et d'envoi simulé de rapport (`11` ou `r`) ne sont pas affichées dans le texte du menu `0-9` afin de garantir une compatibilité exacte (`diff` vide) avec les 6 scénarios de référence `v1.0.0` exécutés par le pipeline CI.
  * L'application fonctionne en mode mono-utilisateur en console (pas d'accès concurrent simultané sur le même fichier CSV).
* **Anomalies connues :** aucune anomalie bloquante connue sur la version `1.2.0`.

---

### Robustesse et gestion des cas d'erreur

1. **Annulation à tout moment** : Durant les saisies interactives (titre, priorité, date ou identifiant), l'utilisateur peut entrer le mot-clé `annuler` pour interrompre l'opération sans modifier l'état en mémoire.
2. **Tolérance aux formats de priorité** : Prise en charge des entrées numériques (`1`, `2`, `3`) et textuelles (`Basse`, `Normale`, `Élevée`), avec tolérance aux variantes accentuées et insensibilité à la casse.
3. **Validation stricte des dates (ISO 8601)** : Format strict `AAAA-MM-JJ` via `ResolverStyle.STRICT`. Les dates inexistantes (ex. `2026-02-30`) sont rejetées avec message explicite ; les dates passées sont acceptées.
4. **Continuité des identifiants (US-10)** : La méthode `recalculerProchainId()` recalcule le prochain identifiant comme `max(id) + 1` pour éviter tout écrasement, même en présence d'identifiants non consécutifs.
5. **Protection contre la corruption (US-11)** : En cas de fichier CSV corrompu ou illisible, l'application lève une exception `FichierCorrompuException` et interrompt son démarrage pour préserver le fichier source sans risquer de l'écraser.
6. **Signalement des échecs d'écriture (US-12)** : En cas d'erreur d'écriture (permissions insuffisantes, support protégé), un message d'erreur est affiché et aucun message de succès n'est émis.

---

### Documentation du projet

* **[Documentation technique complète TaskFlow 1.2.0 (Word)](docs/Documentation_TaskFlow.docx)**
* [Documentation de l'exécution conteneurisée (Docker & Compose)](docs/docker.md)
* [Documentation de construction, dépendances et Fat-JAR](docs/build.md)
* [Journal des refactorings (R1 à R6)](docs/refactoring.md)
* [Charte d'organisation et workflow Git](docs/organisation.md)
* [Dossier de vérification et assurance qualité](docs/verification.md)
