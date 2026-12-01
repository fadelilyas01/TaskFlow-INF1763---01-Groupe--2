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
ca.inf1763.equipe02:taskflow:jar:1.1.0-SNAPSHOT
+- ch.qos.logback:logback-classic:jar:1.6.8:compile
|  +- ch.qos.logback:logback-core:jar:1.6.8:compile
|  \- org.slf4j:slf4j-api:jar:2.0.19:compile
+- org.apache.poi:poi-ooxml:jar:5.4.0:compile
|  +- org.apache.poi:poi:jar:5.4.0:compile
|  |  +- commons-codec:commons-codec:jar:1.17.1:compile
|  |  +- org.apache.commons:commons-math3:jar:3.6.1:compile
|  |  \- com.zaxxer:SparseBitSet:jar:1.3:compile
|  +- org.apache.poi:poi-ooxml-lite:jar:5.4.0:compile
|  +- org.apache.xmlbeans:xmlbeans:jar:5.3.0:compile
|  +- org.apache.commons:commons-compress:jar:1.27.1:compile
|  |  \- org.apache.commons:commons-lang3:jar:3.16.0:compile
|  +- commons-io:commons-io:jar:2.18.0:compile
|  +- com.github.virtuald:curvesapi:jar:1.08:compile
|  +- org.apache.logging.log4j:log4j-api:jar:2.24.3:compile
|  \- org.apache.commons:commons-collections4:jar:4.4:compile
\- org.apache.logging.log4j:log4j-to-slf4j:jar:2.24.3:compile
```

#### Impact sur la taille

| Élément | Taille |
|---|---|
| JAR de TaskFlow seul | 37 Ko |
| Total des JAR dans `target/` | 20 Mo |

- **Méthode de mesure :** utilisation de `ls -lh` pour mesurer chaque JAR séparément et de `du -ch` pour calculer la taille totale des JAR.
- **Plus gros fichiers :** `poi-ooxml-lite` (5,7 Mo), `poi` (2,9 Mo), puis `commons-math3` et `xmlbeans` (2,1 Mo chacun). Ces bibliothèques arrivent toutes indirectement par `poi-ooxml`.
- **Poids de la journalisation :** `logback-core`, `logback-classic`, `slf4j-api` et le pont `log4j-to-slf4j` représentent environ 1 Mo au total.
- **Conséquence pour la livraison :** dans le cadre de l'Issue #38, le plugin Maven Shade a été configuré pour inclure les dépendances dans un Fat-JAR autonome. Le fichier `taskflow-1.1.0-all.jar` a été généré avec succès et sa taille mesurée est de 20 523 232 octets, soit environ 19,6 Mio.

### 2.2 Analyse des Dépendances Directes et Transitives
- **Dépendances directes** (déclarées dans le `pom.xml`) :
  - `logback-classic` : son rôle dans TaskFlow est d'écrire le journal dans `logs/taskflow.log`.
  - `poi-ooxml` : son rôle dans TaskFlow est de créer le fichier Excel `.xlsx`.
  - `log4j-to-slf4j` : son rôle dans TaskFlow est de rediriger les messages de Log4j vers SLF4J.
- **Dépendances transitives** (14, que Maven télécharge parce qu'une autre dépendance en a besoin) :
  - Amenées par `logback-classic` : `logback-core` et `slf4j-api`.
  - Amenées par `poi-ooxml` : `poi`, `poi-ooxml-lite`, `xmlbeans`, `commons-compress`, `commons-io`, `curvesapi`, `log4j-api`, `commons-collections4`, `commons-codec`, `commons-math3`, `SparseBitSet` et `commons-lang3`.
- **Pourquoi `slf4j-api` est présent :** il n'est pas déclaré dans le `pom.xml`, mais il arrive par `logback-classic`. Notre code l'utilise : `Main` et `SaisieUtilisateur` importent `org.slf4j`.
- **Exemple à deux niveaux :** `commons-lang3` arrive par `commons-compress`, qui arrive par `poi-ooxml`.
- **Portée `compile` :** c'est la portée par défaut quand rien n'est indiqué. La bibliothèque est disponible à la compilation, aux tests et à l'exécution. Ses dépendances sont aussi transmises au projet, et elles devront se retrouver dans le JAR unique du #38.

### 2.3 Justification des Versions Choisies (Gestion Sémantique – SemVer)

**Gestion sémantique de version (SemVer) :** un numéro suit la forme MAJEUR.MINEUR.CORRECTIF.

- **MAJEUR** change quand une modification incompatible risque de casser le code existant.
- **MINEUR** change quand une nouvelle fonctionnalité est ajoutée sans casser la compatibilité.
- **CORRECTIF** change quand un bogue est corrigé sans modifier les fonctionnalités existantes.

| Bibliothèque | Version | Stable ? | Pourquoi cette version |
|---|---|---|---|
| `logback-classic` | 1.6.8 | Oui | Publiée le 19 novembre 2026. C'est la version la plus récente de la liste consultée. Il faut vérifier si elle était déjà disponible au début du mini-projet. |
| `poi-ooxml` | 5.4.0 | Oui | Version stable, mais dépassée par les versions 5.5.1 et 6.0.0. Elle ne correspond donc pas à la dernière version stable disponible. |
| `log4j-to-slf4j` | 2.24.3 | Oui | Version alignée sur `log4j-api` 2.24.3 afin de conserver la compatibilité entre les deux composants. Cependant, cette version n'est plus la dernière de la famille Log4j. |

**Exemple :** dans la version `2.24.3`, le MAJEUR est `2`, le MINEUR est `24` et le CORRECTIF est `3`.

**Limite connue :** les versions `poi-ooxml` 5.4.0 et `log4j-to-slf4j` 2.24.3 ne correspondent pas aux dernières versions stables disponibles. Cet écart ne respecte pas entièrement la consigne demandant d'utiliser les dernières versions stables au début du mini-projet. La mise à jour de POI et l'alignement du pont Log4j avec une version plus récente de `log4j-api` restent à confirmer avec Djela. Aucune décision définitive de l'équipe n'est considérée comme prise à ce stade.

Par ailleurs, SemVer reste une convention : elle facilite l'évaluation du risque d'une mise à jour, mais ne garantit pas automatiquement la compatibilité.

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

### 3.1 Configuration du Fat-JAR

- **Plugin retenu :** `maven-shade-plugin`, version `3.6.1`.
- **Objectif :** générer un Fat-JAR autonome contenant les classes du projet et toutes les dépendances nécessaires à son exécution.
- **Phase utilisée :** `package` du cycle de vie Maven.
- **Classe principale :** `ca.inf1763.taskflow.Main`.
- **Version du projet :** `1.1.0`.
- **Classificateur du Fat-JAR :** `all`.

### 3.2 Construction du projet

Sous Windows, depuis la racine du projet :

```powershell
.\mvnw.cmd clean package
```

Sous Linux ou macOS :

```bash
./mvnw clean package
```

La construction Maven a réussi avec le message `BUILD SUCCESS`.

Deux fichiers JAR ont été générés dans le dossier `target/` :

| Fichier | Taille en octets | Description |
|---|---:|---|
| `taskflow-1.1.0.jar` | 38 021 | JAR standard |
| `taskflow-1.1.0-all.jar` | 20 523 232 | Fat-JAR avec les dépendances |

### 3.3 Exécution du Fat-JAR

Pour démarrer TaskFlow :

```bash
java -jar target/taskflow-1.1.0-all.jar
```

Le Fat-JAR permet de lancer l'application sans installer Maven ni télécharger séparément les dépendances, à condition de disposer d'une version compatible de Java.

### 3.4 Vérifications effectuées

Les vérifications suivantes ont été réalisées :

- Construction Maven réussie.
- Génération du Fat-JAR réussie.
- Démarrage et fermeture de TaskFlow réussis.
- Création du fichier Excel `test-export.xlsx` avant la fusion avec `main`.
- Synchronisation de la branche avec `main`.
- Exécution des six scénarios de non-régression après la fusion avec `main`.

Résultat des tests de non-régression :

```text
=== BILAN ===
Reussis : 6
Echecs : 0
```

Maven Shade affiche des avertissements concernant certaines ressources présentes dans plusieurs dépendances. Ces avertissements n'ont pas empêché la construction ni le démarrage de l'application.

### 3.5 Préparation de la release v1.1.0

La version du projet est passée de `1.1.0-SNAPSHOT` à `1.1.0`.

Le fichier `taskflow-1.1.0-all.jar` constitue l'artefact prévu pour la livraison.

La Pull Request #52 a été créée pour intégrer les modifications de l'Issue #38 dans la branche `main`.

La publication de la release GitHub `v1.1.0` sera effectuée après validation et fusion de la Pull Request.

---

## 4. Problématique Log4j et Solution Retenue (Section 5.3)


### 4.1 Problème rencontré

Apache POI utilise indirectement `log4j-api`, qui est amenée dans le projet par la dépendance `poi-ooxml`. C'est `log4j-api` qui fournit l'API de journalisation, mais aucun fournisseur de journalisation compatible n'était détecté lors de l'exécution.

**Reproduction :** commenter la dépendance `log4j-to-slf4j` dans le fichier `pom.xml`, reconstruire le projet, puis lancer l'exportation des tâches avec l'option 10 du menu.

**Message observé :**

```text
2026-11-30T04:36:43.017475Z main ERROR Log4j API could not find a logging provider.
```

**Cause et effet :** `log4j-api` ne trouvait aucun fournisseur de journalisation pour transmettre ses messages. Un message d'erreur apparaissait donc dans la console. Malgré ce message d'erreur, l'exportation fonctionnait correctement et les 9 tâches étaient enregistrées dans `data/taches.xlsx`.


### 4.2 Solution retenue

**Dépendance :** `org.apache.logging.log4j:log4j-to-slf4j`, version `2.24.3`.

**Trajet prévu des messages :**

```text
Apache POI → log4j-api → log4j-to-slf4j → SLF4J → Logback → logs/taskflow.log
```

Le pont `log4j-to-slf4j` permet de rediriger les messages de Log4j vers SLF4J, qui les transmet ensuite à Logback pour leur écriture dans le fichier journal.

**Vérification :** après avoir réactivé la dépendance dans le `pom.xml` et reconstruit le projet, l'exportation avec l'option 10 a de nouveau réussi. Les 9 tâches ont été exportées dans `data/taches.xlsx`, sans apparition du message d'erreur Log4j dans la console.

**Nuance :** le trajet présenté correspond au fonctionnement prévu de la chaîne de journalisation. Aucun message provenant explicitement d'Apache POI n'a été identifié dans les lignes du fichier `logs/taskflow.log` consultées. L'absence du message d'erreur confirme que le problème initial n'est plus observé, mais ne prouve pas à elle seule que des messages de POI ont effectivement parcouru toute la chaîne.