# INF1763 — Système d'exploitation et environnement de développement
## Mini-Projet 1 : TaskFlow (Gestionnaire de tâches en console)

**Université du Québec en Outaouais (UQO)**  
**Département d'informatique et d'ingénierie**  
**Session :** Automne 2026  
**Groupe :** Groupe 2  

---

### Membres de l'équipe

| Membre | Identifiant GitHub | Rôle | Contributions & User Stories |
| :--- | :--- | :--- | :--- |
| **Ilyas Fadel** | [`fadelilyas01`](https://github.com/fadelilyas01) | Lead Développeur / Persistance & Tâches | **US-07**, **US-08**, **US-11** (PRs [#14](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/14), [#15](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/15), [#16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16)) |
| **Souleymane Traoré** | [`TSouleymane`](https://github.com/TSouleymane) | Développeur / Création de tâches | **US-01**, **US-03**, **US-12** (PRs [#17](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/17), [#18](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/18), [#19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19)) |
| **Djela** | [`Djela7`](https://github.com/Djela7) | Développeur / Statuts & Priorités | **US-02**, **US-04**, **US-12** (PRs [#19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19), [#20](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/20), [#21](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/21)) |
| **Ygseven** | [`ygseven`](https://github.com/ygseven) | Développeur / Édition & Robustesse | **US-05**, **US-06**, **US-11** (PRs [#16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16), [#22](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/22), [#23](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/23)) |
| **Serigne Fallou** | [`serignefalloud079`](https://github.com/serignefalloud079) | Développeur / Rechargement & Continuité | **US-09**, **US-10** (PRs [#24](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/24), [#25](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/25)) |

---

### Présentation du projet
TaskFlow est une application en ligne de commande développée en Java (JDK 8+, sans dépendance externe) dans le cadre du cours INF1763. L'application permet la gestion de tâches de soutien technique et assure la persistance des données dans un fichier local au format CSV (`data/taches.csv`).

Le système implémente l'ensemble des 12 récits utilisateurs (User Stories) définis pour les Itérations 1 et 2 du projet.

---

### Matrice des 12 User Stories

| Réf | Intitulé de la User Story | Priorité | Estimation | Statut | Pull Request |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **US-01** | Ajouter une tâche avec seulement un titre | Normale | 2 SP | Validé | [PR #17](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/17) |
| **US-02** | Ajouter une tâche en choisissant la priorité (`Basse`, `Normale`, `Élevée`) | Normale | 2 SP | Validé | [PR #20](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/20) |
| **US-03** | Ajouter une tâche avec une échéance (`AAAA-MM-JJ`) | Normale | 2 SP | Validé | [PR #18](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/18) |
| **US-04** | Marquer une tâche comme terminée | Élevée | 2 SP | Validé | [PR #21](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/21) |
| **US-05** | Modifier la priorité d'une tâche existante | Normale | 2 SP | Validé | [PR #22](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/22) |
| **US-06** | Attribuer ou modifier l'échéance d'une tâche existante | Normale | 3 SP | Validé | [PR #23](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/23) |
| **US-07** | Retirer l'échéance d'une tâche existante | Basse | 1 SP | Validé | [PR #14](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/14) |
| **US-08** | Sauvegarde explicite des données dans un fichier local | Élevée | 3 SP | Validé | [PR #15](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/15) |
| **US-09** | Rechargement automatique au démarrage | Élevée | 3 SP | Validé | [PR #24](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/24) |
| **US-10** | Continuité et unicité des identifiants après rechargement | Normale | 2 SP | Validé | [PR #25](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/25) |
| **US-11** | Détection et gestion d'un fichier corrompu ou illisible | Normale | 3 SP | Validé | [PR #16](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/16) |
| **US-12** | Signalement des échecs d'écriture lors de la sauvegarde | Normale | 2 SP | Validé | [PR #19](https://github.com/fadelilyas01/Mini_Projet_1-INF1763---01-Groupe--2/pull/19) |

---

### Structure du projet

```text
Mini_Projet_1-INF1763---01-Groupe--2/
├── bin/                          # Fichiers compilés (.class) [ignoré par Git]
├── data/
│   ├── taches.csv                # Fichier CSV contenant les tâches persistées (RFC 4180)
│   └── fichier_invalide.csv      # Jeu de test pour la détection d'erreurs (US-11)
├── docs/
│   ├── organisation.md           # Rôles de l'équipe et méthodologie Git
│   └── verification.md           # Protocoles de tests et critères d'acceptation
├── src/
│   ├── FichierCorrompuException.java # Exception levée lors d'une corruption de fichier
│   ├── GestionnaireFichier.java  # Lecture et écriture du fichier CSV (RFC 4180)
│   ├── GestionnaireTaches.java   # Gestion de la collection des tâches en mémoire
│   ├── Main.java                 # Point d'entrée de l'application et boucle de menu
│   ├── SaisieUtilisateur.java    # Gestion des entrées et validations console
│   └── Tache.java                # Entité métier (identifiant, titre, priorité, échéance, statut)
├── .gitignore                    # Fichiers et dossiers exclus du suivi Git
└── README.md                     # Documentation générale du projet
```

---

### Instructions de compilation et d'exécution

#### Prérequis
* Java Development Kit (JDK) 8 ou version supérieure.
* Terminal configuré en UTF-8.

#### Compilation
Depuis la racine du projet :
```bash
javac -encoding UTF-8 -d bin src/*.java
```

#### Exécution
```bash
java -Dfile.encoding=UTF-8 -cp bin Main
```

---

### Interface et menu de l'application

Au lancement, le programme charge automatiquement les données depuis `data/taches.csv` (US-09) et affiche le menu interactif :

```text
Données rechargées avec succès : 8 tâche(s) présente(s).
=== Résumé des tâches rechargées ===
À faire   : 3
En cours  : 1
Terminées : 4
Total     : 8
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

#### Exemple d'affichage tabulaire (Option 4)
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

### Format de persistance des données (`data/taches.csv`)

Les données sont sauvegardées sous la forme d'un fichier texte au format CSV conforme à la RFC 4180 :
```csv
id,titre,priorite,echeance,statut
```

* **id** : Entier positif identifiant chaque tâche de manière unique.
* **titre** : Description textuelle de la tâche (échappée entre guillemets si elle contient une virgule ou des guillemets).
* **priorite** : Niveau de priorité parmi `BASSE`, `NORMALE` ou `ELEVEE`.
* **echeance** : Date au format `AAAA-MM-JJ` (ex. `2026-10-25`), ou chaîne vide si aucune date n'est définie.
* **statut** : État d'avancement parmi `A_FAIRE`, `EN_COURS` ou `TERMINEE`.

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

* [Charte d'organisation et workflow Git](docs/organisation.md)
* [Dossier de vérification et assurance qualité](docs/verification.md)
