# Organisation de l'Équipe et Gestion de Projet - TaskFlow

## 1. Contexte du Projet
- **Cours** : INF1763 - Système d'exploitation et environnement de développement
- **Groupe** : Groupe 2
- **Dépôt** : `Mini_Projet_1-INF1763---01-Groupe--2`
- **Application** : TaskFlow (Gestionnaire de tâches en console avec persistance CSV)

---

## 2. Membres de l'Équipe et Répartition des Rôles

| Membre | Identifiant GitHub | Rôle principal | Issues assignées | Statut d'avancement |
| :--- | :--- | :--- | :--- | :--- |
| **Ilyas Fadel** | `fadelilyas01` | Lead Développeur / Persistance & Tâches | **#7** (US-07), **#8** (US-08), **#11** (US-11) | **Terminé & Fusionné (PRs #14, #15, #16)** |
| **Souleymane Traoré** | `TSouleymane` | Développeur / Création de tâches | **#1** (US-01), **#3** (US-03), **#12** (US-12) | **Terminé & Fusionné (PRs #17, #18, #19)** |
| **Djela** | `Djela7` | Développeur / Statuts & Priorités | **#2** (US-02), **#4** (US-04), **#12** (US-12) | **Terminé & Fusionné (PRs #19, #20, #21)** |
| **Ygseven** | `ygseven` | Développeur / Édition & Robustesse | **#5** (US-05), **#6** (US-06), **#11** (US-11) | **Terminé & Fusionné (PRs #16, #22, #23)** |
| **Serigne Fallou** | `serignefalloud079` | Développeur / Rechargement & Continuité | **#9** (US-09), **#10** (US-10) | **Terminé & Fusionné (PRs #24, #25)** |

---

## 3. Matrice Complète des User Stories

| Réf | Intitulé de la User Story | Responsable(s) | Priorité | Estimation (SP) | Itération | Statut |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **US-01** | Ajouter une tâche avec seulement un titre | TSouleymane | Normale | 2 SP | Itération 1 | **Validé (PR #17)** |
| **US-02** | Ajouter une tâche en choisissant la priorité | Djela7 | Normale | 2 SP | Itération 1 | **Validé (PR #20)** |
| **US-03** | Ajouter une tâche avec une échéance | TSouleymane | Normale | 2 SP | Itération 1 | **Validé (PR #18)** |
| **US-04** | Marquer une tâche comme terminée | Djela7 | Élevée | 2 SP | Itération 1 | **Validé (PR #21)** |
| **US-05** | Modifier la priorité d'une tâche | ygseven | Normale | 2 SP | Itération 2 | **Validé (PR #22)** |
| **US-06** | Attribuer ou modifier l'échéance d'une tâche | ygseven | Normale | 3 SP | Itération 2 | **Validé (PR #23)** |
| **US-07** | Retirer l'échéance d'une tâche | fadelilyas01 | Basse | 1 SP | Itération 2 | **Validé (PR #14)** |
| **US-08** | Sauvegarde explicite des données dans un fichier local | fadelilyas01 | Élevée | 3 SP | Itération 2 | **Validé (PR #15)** |
| **US-09** | Rechargement automatique au démarrage | serignefalloud079 | Élevée | 3 SP | Itération 2 | **Validé (PR #24)** |
| **US-10** | Continuité et unicité des identifiants après rechargement | serignefalloud079 | Normale | 2 SP | Itération 2 | **Validé (PR #25)** |
| **US-11** | Détection et gestion d'un fichier corrompu ou illisible | fadelilyas01, ygseven | Normale | 3 SP | Itération 2 | **Validé (PR #16)** |
| **US-12** | Signalement des échecs d'écriture lors de la sauvegarde | Djela7, TSouleymane | Normale | 2 SP | Itération 2 | **Validé (PR #19)** |

---

## 4. Règles de Contribution et Workflow Git

Pour garantir une traçabilité rigoureuse et respecter les exigences académiques :

### 4.1 Règle de branchement
1. **La branche `main` est protégée** : aucun commit direct n'est autorisé en dehors de l'initialisation du socle commun (`Tache.java`, etc.).
2. **Une branche par User Story / Issue** créée depuis `main` à jour :
   * Format : `feature/us-XX-<nom-court>` (ex. `feature/us-07-retirer-echeance`, `feature/us-01-ajout-titre`).
3. Les branches sont synchronisées avec `git pull origin main` avant toute soumission.

### 4.2 Convention de Commit
Les messages de commit doivent respecter le format *Conventional Commits* et faire référence explicite à l'issue GitHub :
```
feat(us-XX): <description concise> (#<issue_id>)

- Détail des modifications
- Respect des critères d'acceptation
```

### 4.3 Processus de Revue de Code (Pull Request)
1. **1 Pull Request par Issue** : il est strictement interdit de regrouper plusieurs issues sans rapport dans une même PR.
   * *Exemple réel du projet* : La Pull Request **#13** soumise par Souleymane a été fermée car elle regroupait US-01 et US-03 en un seul bloc sans traçabilité unitaire. Souleymane doit soumettre deux PR distinctes : une pour l'US-01 et une pour l'US-03.
2. Chaque PR doit obligatoirement inclure :
   * La description précise des changements apportés.
   * La liste à cocher des critères d'acceptation vérifiés.
   * La commande de fermeture automatique de l'issue (`Closes #ID`).
   * La validation des tests (compilation `javac` sans erreur et exécution des cas de tests).

---

## 5. Planning des Itérations (Mini-Projet 1)
- **Itération 1 (Fondations et Gestion des Tâches)** :
  - Socle modèle (`Tache.java`, `GestionnaireTaches.java`)
  - US-01, US-02, US-03, US-04
- **Itération 2 (Édition avancée, Persistance et Robustesse)** :
  - US-05, US-06, US-07 (fait)
  - US-08 (fait), US-09, US-10, US-11 (fait), US-12

---

## 6. Mini-Projet 2 : Qualité du Code et Automatisation du Build

### 6.1 Matrice de Répartition et Contribution Observable (5 Membres)

Conformément à la section 7.2 du mandat du mini-projet 2, chaque membre est l'auteur d'au moins **une PR de refactoring (Volet A)** et d'au moins **une PR sur les volets B, C ou D**.

| Membre | GitHub | Volet A : Refactoring (Code) | Volets B, C ou D (Build, Deps, Artefact) | Issues assignées | Statut |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Ilyas Fadel** | `fadelilyas01` | **Refactoring R1** (Séparation persistance CSV) & **R6** (Code dupliqué) | **Volet B** : Structure standard Maven, `pom.xml`, Wrapper | **#30**, **#40**, **#34** | À faire |
| **Souleymane Traoré** | `TSouleymane` | **Refactoring R2** : Constantes, énumérations & valeurs magiques | **Volet C** : Journalisation d'entreprise SLF4J & Logback | **#31**, **#35** | Terminé |
| **Djela** | `Djela7` | **Refactoring R3** : Extraction de méthodes & découpage méthodes longues | **Volet C** : Export Excel Apache POI (US-13 & US-14) | **#32**, **#36** | Terminé |
| **Ygseven** | `ygseven` | **Refactoring R4** : Séparation responsabilités UI (Extract View) | **Volet C** : Unification logging POI (Log4j->SLF4J) & `docs/build.md` | **#33**, **#37** | À faire |
| **Serigne Fallou** | `serignefalloud079` | **Filet de sécurité** (#29) & **Refactoring R5** (Renommage explicite) | **Volet D** : Packaging Fat-JAR (`maven-shade`), Release v1.1.0 & Vérifications | **#29**, **#39**, **#38** | À faire |

### 6.2 Référentiel des Issues GitHub - Mini-Projet 2

| N° Issue | Volet | Titre de l'Issue | Responsable | Branche dédiée |
| :--- | :--- | :--- | :--- | :--- |
| **#29** | Volet A | Filet de sécurité avant refactoring et scénarios rejouables | `serignefalloud079` | `feature/securite-scenarios-rejouables` |
| **#30** | Volet A | Refactoring R1 : Séparation de la persistance CSV et logique métier | `fadelilyas01` | `refactor/R1-separation-persistance-csv` |
| **#31** | Volet A | Refactoring R2 : Élimination des chaînes et valeurs magiques | `TSouleymane` | `refactor/R2-constantes-et-valeurs-magiques` |
| **#32** | Volet A | Refactoring R3 : Extraction de méthodes et découpage méthodes longues | `Djela7` | `refactor/R3-extraction-methodes-longues` |
| **#33** | Volet A | Refactoring R4 : Séparation des responsabilités : extraction vue console | `ygseven` | `refactor/R4-extraction-vue-console` |
| **#39** | Volet A | Refactoring R5 : Renommage explicite des identificateurs et méthodes | `serignefalloud079` | `refactor/R5-renommage-explicite` |
| **#40** | Volet A | Refactoring R6 : Élimination du code dupliqué pour la validation de tâches | `fadelilyas01` | `refactor/R6-elimination-code-duplique` |
| **#34** | Volet B | Adoption de la structure standard Maven, pom.xml et Maven Wrapper | `fadelilyas01` | `feature/maven-migration-structure` |
| **#35** | Volet C | Journalisation d'entreprise avec SLF4J et Logback | `TSouleymane` | `feature/journalisation-slf4j-logback` |
| **#36** | Volet C | Export Excel avec Apache POI (US-13 & US-14) | `Djela7` | `feature/export-excel-apache-poi` |
| **#37** | Volet C | Unification du logging POI (Pont Log4j-SLF4J) et analyse dépendances | `ygseven` | `feature/unification-logs-poi-build-doc` |
| **#38** | Volet D | Packaging Fat-JAR exécutable, Release GitHub v1.1.0 et vérifications | `serignefalloud079` | `feature/fatjar-release-et-verifications` |

