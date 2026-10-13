# TaskFlow — Gestionnaire de Tâches en Console

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Projet](https://img.shields.io/badge/Cours-INF1763-blue)](https://uqo.ca/)
[![Statut](https://img.shields.io/badge/Avancement-12%20%2F%2012%20User%20Stories%20(100%25)-success)](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/issues)
[![Build](https://img.shields.io/badge/Compilation-Javac%20OK-brightgreen)]()

**TaskFlow** est une application console modulaire et robuste développée en Java pur (sans dépendance externe) pour le cours **INF1763 — Système d'exploitation et environnement de développement** à l'Université du Québec en Outaouais (UQO).

Elle permet de gérer des tâches de soutien technique (création, priorisation, planification d'échéances, suivi de statuts, persistance CSV, tolérance aux pannes et intégrité des données).

---

## 👥 Équipe et Rôles (Groupe 2)

| Membre | Identifiant GitHub | Rôle | Contributions & User Stories |
| :--- | :--- | :--- | :--- |
| **Ilyas Fadel** | [`fadelilyas01`](https://github.com/fadelilyas01) | **Lead Développeur / Persistance & Tâches** | **US-07**, **US-08**, **US-11** (PRs [#14](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/14), [#15](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/15), [#16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16)) |
| **Souleymane Traoré** | [`TSouleymane`](https://github.com/TSouleymane) | Développeur / Création de tâches | **US-01**, **US-03**, **US-12** (PRs [#17](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/17), [#18](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/18), [#19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19)) |
| **Djela** | [`Djela7`](https://github.com/Djela7) | Développeur / Statuts & Priorités | **US-02**, **US-04**, **US-12** (PRs [#19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19), [#20](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/20), [#21](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/21)) |
| **Ygseven** | [`ygseven`](https://github.com/ygseven) | Développeur / Édition & Robustesse | **US-05**, **US-06**, **US-11** (PRs [#16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16), [#22](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/22), [#23](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/23)) |
| **Serigne Fallou** | [`serignefalloud079`](https://github.com/serignefalloud079) | Développeur / Rechargement & Continuité | **US-09**, **US-10** (PRs [#24](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/24), [#25](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/25)) |

---

## 📋 Matrice des 12 User Stories Implémentées

Toutes les exigences du cahier des charges ont été implémentées selon le protocole Git de l'équipe (une branche dédiée par fonctionnalité, un commit normé et une Pull Request unitaire validée) :

| Réf | Intitulé de la User Story | Priorité | Estimation | Statut | Pull Request |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **US-01** | Ajouter une tâche avec seulement un titre | Normale | 2 SP | **Validé** | [PR #17](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/17) |
| **US-02** | Ajouter une tâche en choisissant la priorité (`Basse`, `Normale`, `Élevée`) | Normale | 2 SP | **Validé** | [PR #20](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/20) |
| **US-03** | Ajouter une tâche avec une échéance (`AAAA-MM-JJ`) | Normale | 2 SP | **Validé** | [PR #18](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/18) |
| **US-04** | Marquer une tâche comme terminée | Élevée | 2 SP | **Validé** | [PR #21](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/21) |
| **US-05** | Modifier la priorité d'une tâche existante | Normale | 2 SP | **Validé** | [PR #22](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/22) |
| **US-06** | Attribuer ou modifier l'échéance d'une tâche existante | Normale | 3 SP | **Validé** | [PR #23](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/23) |
| **US-07** | Retirer l'échéance d'une tâche existante | Basse | 1 SP | **Validé** | [PR #14](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/14) |
| **US-08** | Sauvegarde explicite des données dans un fichier CSV local | Élevée | 3 SP | **Validé** | [PR #15](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/15) |
| **US-09** | Rechargement automatique des tâches au démarrage | Élevée | 3 SP | **Validé** | [PR #24](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/24) |
| **US-10** | Continuité et unicité des identifiants après rechargement | Normale | 2 SP | **Validé** | [PR #25](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/25) |
| **US-11** | Détection et gestion d'un fichier corrompu ou illisible | Normale | 3 SP | **Validé** | [PR #16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16) |
| **US-12** | Signalement explicite des échecs d'écriture sur le disque | Normale | 2 SP | **Validé** | [PR #19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19) |

---

## 🏛️ Architecture et Structure du Projet

Le code source applique les principes de responsabilité unique (SRP), de haute cohésion et de faible couplage :

```text
Mini_Projet_1-INF1763---01-Groupe--2/
├── bin/                          # Bytecode Java compilé (.class) [ignoré par Git]
├── data/
│   ├── taches.csv                # Fichier de persistance CSV (RFC 4180)
│   └── fichier_invalide.csv      # Jeu de test de robustesse aux corruptions (US-11)
├── docs/
│   ├── organisation.md           # Charte de travail, rôles et workflow Git de l'équipe
│   └── verification.md           # Dossier d'assurance qualité, grille de tests et validation
├── src/
│   ├── FichierCorrompuException.java # Exception métier personnalisée en cas de fichier mal formé
│   ├── GestionnaireFichier.java  # Lecture/Écriture CSV stricte, parsing RFC 4180 et validations
│   ├── GestionnaireTaches.java   # Gestion de la collection en mémoire, unicité ID, règles métier
│   ├── Main.java                 # Point d'entrée de l'application et boucle de menu interactif
│   ├── SaisieUtilisateur.java    # Contrôleur d'interaction console, validation des saisies
│   └── Tache.java                # Modèle de domaine (identifiant, titre, priorité, échéance, statut)
├── .gitignore                    # Exclusion des fichiers compilés et métadonnées d'IDE
└── README.md                     # Documentation générale du projet
```

---

## 🚀 Guide de Démarrage Rapide

### Prérequis
* **Java Development Kit (JDK)** version 8 ou supérieure (JDK 17+ recommandé).
* Encodage recommandé du terminal : **UTF-8**.

### 1. Cloner le dépôt
```bash
git clone https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2.git
cd Mini_Projet_1-INF1763---01-Groupe--2
```

### 2. Compilation
Compilez toutes les classes Java dans le dossier `bin/` avec l'encodage UTF-8 :

**Sous Windows (PowerShell / CMD) :**
```powershell
javac -encoding UTF-8 -d bin src/*.java
```

**Sous Linux / macOS (Bash) :**
```bash
javac -encoding UTF-8 -d bin src/*.java
```

### 3. Exécution
Lancez l'application en spécifiant l'encodage UTF-8 pour la console :

**Sous Windows (PowerShell / CMD) :**
```powershell
java -Dfile.encoding=UTF-8 -cp bin Main
```

**Sous Linux / macOS (Bash) :**
```bash
java -Dfile.encoding=UTF-8 -cp bin Main
```

---

## 💻 Interface Console et Menu Interactif

Au démarrage, TaskFlow recharge automatiquement les données présentes dans `data/taches.csv` et affiche le menu principal :

```text
Données rechargées avec succès : 8 tâche(s) présente(s).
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

### Exemple d'affichage tabulaire (Option `4`) :
```text
=========================================================================================
ID     | STATUT       | PRIORITÉ   | ÉCHÉANCE     | TITRE
-----------------------------------------------------------------------------------------
#1     | TERMINEE     | NORMALE    | 2026-10-05   | Initialisation du dépôt et configuration du workflow Git
#2     | TERMINEE     | ELEVEE     | 2026-10-06   | Modélisation des entités Tache et GestionnaireTaches
#3     | TERMINEE     | ELEVEE     | 2026-10-07   | Implémentation du module de persistance CSV et gestion des erreurs
#4     | TERMINEE     | NORMALE    | 2026-10-08   | Développement des flux interactifs de saisie utilisateur
#5     | EN_COURS     | ELEVEE     | 2026-10-20   | Rédaction du dossier de vérification et assurance qualité
#6     | A_FAIRE      | NORMALE    | 2026-10-22   | Préparation du support de présentation pour l'équipe
#7     | A_FAIRE      | BASSE      | -            | Audit de robustesse aux entrées invalides et cas limites
#8     | A_FAIRE      | ELEVEE     | 2026-10-25   | Validation finale et remise académique du projet TaskFlow
=========================================================================================
Total : 8 tâche(s) répertoriée(s).
```

---

## 🛡️ Robustesse et Gestion des Cas d'Erreur

Le projet a été développé avec une attention rigoureuse apportée à l'intégrité des données et à la résilience :

1. **Annulation sécurisée** : À tout moment lors d'une interaction (saisie de titre, priorité, date ou identifiant), l'utilisateur peut saisir `annuler` pour interrompre l'opération sans impact sur la collection en mémoire.
2. **Tolérance aux formats de priorité** : Prise en charge des chiffres (`1`, `2`, `3`) et des dénominations textuelles (`Basse`, `Normale`, `Élevée`), insensible à la casse et tolérante aux variantes accentuées.
3. **Validation stricte des dates (ISO 8601)** : Format attendu `AAAA-MM-JJ` avec résolveur strict (`ResolverStyle.STRICT`). Les dates inexistantes (ex. `2026-02-30`) sont rejetées avec message explicite ; les dates passées sont acceptées pour l'historisation.
4. **Continuité des identifiants** : La méthode `recalculerProchainId()` garantit que chaque nouvel identifiant est strictement supérieur au maximum existant (`max(id) + 1`), évitant tout écrasement même après plusieurs cycles d'arrêt/redémarrage ou en cas de trous dans la numérotation.
5. **Protection contre la corruption (US-11)** : Si le fichier CSV source est corrompu ou mal formé, une exception `FichierCorrompuException` est levée et le démarrage est interrompu immédiatement afin de ne jamais altérer, vider ou écraser le fichier source endommagé.
6. **Échecs d'écriture disque (US-12)** : En cas d'impossibilité d'écriture (permissions restreintes, support protégé, chemin erroné), l'utilisateur est clairement averti et aucun message de succès n'est affiché.

---

## 📖 Documentation Détaillée

* **[Charte d'équipe et Workflow Git](docs/organisation.md)** : Règles de contribution, convention *Conventional Commits*, politique de branches et revue de Pull Request.
* **[Dossier de Vérification et Tests](docs/verification.md)** : Grille complète d'acceptation, description des cas de test nominaux et cas limites, procès-verbaux de validation.
