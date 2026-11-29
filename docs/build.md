# Documentation de la Construction et des Dépendances — TaskFlow

## 1. Structure du Projet Maven et Rôle du `pom.xml` (Section 4.2)
- **Arborescence adoptée :**
  - `src/main/java/` : code source de l'application
  - `src/main/resources/` : fichiers de configuration (ex: `logback.xml`)
  - `target/` : artefacts compilés et binaires (exclus de Git)
- **Rôle des sections du `pom.xml` :**
  - `groupId` (`ca.inf1763.equipe02`) : identifiant d'organisation/équipe.
  - `artifactId` (`taskflow`) : identifiant unique du livrable.
  - `version` (`1.1.0-SNAPSHOT` puis `1.1.0`) : cycle de vie du projet.
  - `properties` : fixation de l'encodage source en `UTF-8` et de la version de Java.
  - `dependencies` : déclaration explicite des bibliothèques nécessaires.
  - `build / plugins` : automatisation de la compilation et packaging en Fat-JAR.

---

## 2. Arbre des Dépendances et Justification des Versions (Section 5.3 & 5.4)

### 2.1 Sortie de `./mvnw dependency:tree`
```
[INFO] ca.inf1763.equipe02:taskflow:jar:1.1.0-SNAPSHOT
...
```

### 2.2 Analyse des Dépendances Directes et Transitives
- **Dépendances directes :**
  - `ch.qos.logback:logback-classic` : implémentation du framework de journalisation.
  - `org.apache.poi:poi-ooxml` : manipulation des classeurs Excel `.xlsx`.
- **Dépendances transitives observées :**
  - `org.slf4j:slf4j-api` : interface d'abstraction de journalisation importée automatiquement par Logback (et Apache POI).
  - Bibliothèques de manipulation XML (ex: `poi-ooxml-lite`, `commons-compress`).

### 2.3 Justification des Versions Choisies (Gestion Sémantique - SemVer)
*(Toutes les versions utilisées sont les dernières versions stables publiées, sans mention SNAPSHOT, ni alpha/beta).*

---

### 2.4 Journalisation et vérification
TaskFlow utilise SLF4J et Logback pour écrire les événements dans `logs/taskflow.log`
en UTF-8. Les messages du journal ne sont pas envoyés sur la console. Les titres
des tâches et les chemins de fichiers ne sont pas consignés ; pour les erreurs
de sauvegarde, le type et la pile de l'exception sont conservés sans son message.

Sous Windows, depuis la racine du projet, lancer :

```powershell
.\verification\rejouer.ps1
.\verification\tester_journalisation.ps1
```

Le premier script compare les six scénarios aux sorties de référence ; le second
vérifie les niveaux de journalisation, la confidentialité et les erreurs. Les
scripts utilisent le Maven Wrapper et isolent leurs données dans des dossiers temporaires.

---

## 3. Artefact Exécutable et Cycle de Vie (Section 6.1)
- **Plugin retenu :** `maven-shade-plugin`
- **Objectif :** Assembler un Uber-JAR/Fat-JAR autonome contenant l'ensemble des classes du projet et des dépendances tierces.
- **Phase mobilisée :** Phase `package` du cycle de vie Maven standard (`default lifecycle`).
- **Configuration Manifest :** Spécification de `ca.inf1763.taskflow.Main` comme classe principale (`Main-Class`).
- **Exécution :** `java -jar target/taskflow-1.1.0.jar` sur tout environnement disposant d'une JVM compatible.

---

## 4. Problématique Log4j et Solution Retenue (Section 5.3)

### 4.1 Problème rencontré
Apache POI s'appuie nativement sur l'API de journalisation Apache Log4j. Lors des opérations d'export, un message d'avertissement de Log4j apparaît dans la console utilisateur, signalant l'absence de configuration Log4j et brisant l'isolation de la console.

### 4.2 Solution d'entreprise appliquée
Pour unifier l'ensemble des logs de l'application sous une seule implémentation (Logback via SLF4J), nous intégrons le pont :
- `org.apache.logging.log4j:log4j-to-slf4j`

Ce pont intercepte tous les messages émis par Apache POI et les redirige de manière transparente vers SLF4J et notre fichier `logs/taskflow.log`, éliminant ainsi tout avertissement parasite dans la console utilisateur.
