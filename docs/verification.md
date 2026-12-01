# Dossier de Vérification et d'Assurance Qualité - TaskFlow

## 1. Objectif du Document
Ce document présente le protocole de vérification du projet TaskFlow. Il détaille la validation des critères d'acceptation pour chaque User Story, les résultats des tests effectués, ainsi que la grille de revue de code pour évaluer les contributions des membres de l'équipe.

---

## 2. Vérification des Issues Réalisées (Ilyas Fadel - `fadelilyas01`)

### 2.1 Issue #7 (US-07) : Retirer l'échéance d'une tâche
- **Branche** : `feature/us-07-retirer-echeance` (PR #14 - Fusionnée)
- **Critères d'acceptation** :
  1. Pour une tâche existante possédant une date limite, l'utilisateur peut supprimer l'échéance ; la tâche repasse à l'état sans échéance et une confirmation est affichée.
  2. Si l'identifiant est introuvable, l'application avertit l'utilisateur sans impacter les autres éléments de la liste.
- **Scénarios de test et résultats** :
  * *Test 1 (Nominal)* : Tâche avec échéance `2026-12-31`. Appel de `retirerEcheance(id)` -> `getEcheance()` retourne `null`, les autres attributs (titre, statut, priorité) sont inchangés. -> **RÉSULTAT : SUCCÈS**.
  * *Test 2 (ID introuvable)* : Appel de `retirerEcheance(999)` -> Retourne `false`, aucun élément de la collection n'est modifié ou supprimé. -> **RÉSULTAT : SUCCÈS**.
  * *Test 3 (Interaction console)* : Saisie de l'ID via `retirerEcheanceInteractive()` -> Message de confirmation `"Succès : L'échéance de la tâche #X a été retirée avec succès."`. -> **RÉSULTAT : SUCCÈS**.
  * *Test 4 (Annulation)* : Saisie du mot `"annuler"` -> Opération interrompue sans modification. -> **RÉSULTAT : SUCCÈS**.

---

### 2.2 Issue #8 (US-08) : Sauvegarde explicite des données dans un fichier local
- **Branche** : `feature/us-08-sauvegarde-locale` (PR #15 - Fusionnée)
- **Critères d'acceptation** :
  1. Lors du déclenchement de la commande de sauvegarde, toutes les informations des tâches (identifiant, titre, priorité, échéance, statut) sont écrites dans un fichier local désigné et un message confirme la réussite.
  2. Les identifiants primaires attribués restent strictement identiques dans le fichier de persistance.
- **Scénarios de test et résultats** :
  * *Test 1 (Structure du fichier)* : Vérification de la présence de l'en-tête standard `id,titre,priorite,echeance,statut`. -> **RÉSULTAT : SUCCÈS**.
  * *Test 2 (Intégrité des données)* : Tâche avec ID=1, ID=2, ID=3 sauvegardées -> Les IDs dans le fichier CSV correspondent exactement (`1,Premiere tache,...`, `2,...`, `3,...`). -> **RÉSULTAT : SUCCÈS**.
  * *Test 3 (Robustesse CSV RFC 4180)* : Tâche avec titre contenant une virgule (`"Tache avec date, et virgule"`) -> Titre correctement entouré de guillemets et échappé. -> **RÉSULTAT : SUCCÈS**.
  * *Test 4 (Confirmation utilisateur)* : Appel de `sauvegarderInteractive()` -> Affiche `"Sauvegarde réussie : X tâche(s) enregistrée(s) avec succès dans data/taches.csv."`. -> **RÉSULTAT : SUCCÈS**.

---

### 2.3 Issue #11 (US-11) : Détection et gestion d'un fichier corrompu ou illisible
- **Branche** : `feature/us-11-detection-fichier-corrompu` (PR #16 - Fusionnée)
- **Critères d'acceptation** :
  1. Si le fichier de données existe mais est mal formé ou illisible, l'application affiche un message clair et interrompt son démarrage.
  2. Le fichier source endommagé n'est ni écrasé, ni vidé, ni altéré lors de cette tentative infructueuse.
- **Scénarios de test et résultats** :
  * *Test 1 (Date impossible)* : Test avec `data/fichier_invalide.csv` contenant la date `2026-02-30` -> Levée de `FichierCorrompuException: Ligne 3 corrompue : échéance invalide '2026-02-30'`. -> **RÉSULTAT : SUCCÈS**.
  * *Test 2 (Non-altération du fichier)* : Comparaison des octets de `data/fichier_invalide.csv` avant et après la tentative de chargement -> Fichier source 100% identique (aucune écriture effectuée). -> **RÉSULTAT : SUCCÈS**.
  * *Test 3 (Arrêt de sécurité au démarrage)* : Dans `Main.java`, capture de l'exception et arrêt immédiat du programme avec affichage des causes de corruption. -> **RÉSULTAT : SUCCÈS**.
  * *Test 4 (Absence de fichier)* : Chargement alors que le fichier n'existe pas -> Démarre sans erreur avec une liste vide (conforme US-09). -> **RÉSULTAT : SUCCÈS**.

---

## 3. Revue et Vérification du Travail des Autres Membres

### 2.4 Issue #1 (US-01) : Ajouter une tâche avec seulement un titre (Souleymane Traoré - `TSouleymane`)
- **Branche** : `feature/us-01-ajout-titre-seul` (PR #17 - Fusionnée)
- **Critères d'acceptation** :
  1. Le titre ne peut pas être null, vide ou composé uniquement d'espaces.
  2. En cas de titre invalide, un message d'erreur est affiché et l'application redemande la saisie ; l'utilisateur peut taper `"annuler"` pour abandonner.
  3. La tâche reçoit un identifiant auto-incrémenté, priorité `NORMALE`, sans échéance (`null`) et statut `A_FAIRE`.
  4. Un message de confirmation affiche l'identifiant attribué.
- **Scénarios de test et résultats** :
  * *Test 1 (Nominal)* : Saisie d'un titre `"Rédiger rapport"` -> Tâche créée avec ID auto-incrémenté, priorité `NORMALE`, statut `A_FAIRE`. -> **RÉSULTAT : SUCCÈS**.
  * *Test 2 (Titre vide / espaces)* : Saisie d'une chaîne vide ou d'espaces -> Message `"Erreur : Le titre ne peut pas être vide..."` et invite renouvelée. -> **RÉSULTAT : SUCCÈS**.
  * *Test 3 (Annulation)* : Saisie de `"annuler"` -> Retourne `null`, aucune tâche n'est ajoutée. -> **RÉSULTAT : SUCCÈS**.

---

### 2.5 Issue #3 (US-03) : Ajouter une tâche avec une échéance (Souleymane Traoré - `TSouleymane`)
- **Branche** : `feature/us-03-ajout-echeance` (PR #18 - Fusionnée)
- **Critères d'acceptation** :
  1. Format strict `AAAA-MM-JJ` attendu (`uuuu-MM-dd` strict).
  2. Les dates passées sont acceptées.
  3. Les formats incorrects (ex. `2026/11/15`) ou dates impossibles (ex. `2026-02-30`) sont refusés avec un message et redemandés.
  4. Si l'utilisateur appuie sur Entrée sans saisir de date, la tâche est créée sans échéance (`null`).
  5. Annulation possible à tout moment (au titre ou à l'échéance).
- **Scénarios de test et résultats** :
  * *Test 1 (Date valide)* : Saisie de `2026-11-20` -> Échéance enregistrée correctement. -> **RÉSULTAT : SUCCÈS**.
  * *Test 2 (Date passée)* : Saisie de `2025-01-01` -> Acceptée sans erreur. -> **RÉSULTAT : SUCCÈS**.
  * *Test 3 (Date impossible)* : Saisie de `2026-02-30` -> Message `"Erreur : Date invalide. Utilisez le format AAAA-MM-JJ..."` et redemande. -> **RÉSULTAT : SUCCÈS**.
  * *Test 4 (Sans date)* : Appui sur Entrée -> Tâche créée avec échéance `null`. -> **RÉSULTAT : SUCCÈS**.
  * *Test 5 (Annulation échéance)* : Saisie `"annuler"` à l'étape date -> Opération annulée, aucune tâche créée. -> **RÉSULTAT : SUCCÈS**.

---

## 3. Revue et Vérification du Travail des Autres Membres

### 3.1 Historique et validation des contributions de Souleymane (`TSouleymane`)
* **PR #13 initiale (Fermée sans merge)** : Regroupait US-01 et US-03 sans séparation. Rejetée pour respecter la traçabilité unitaire.
* **Résolution exemplaire** : Souleymane a redécoupé son travail en deux branches propres :
  * **PR #17 (US-01)** : Validée, testée et fusionnée dans `main`.
  * **PR #18 (US-03)** : Validée, testée et fusionnée dans `main`.
* **Branche US-12 (`feature/us-12-signalement-echec-ecriture`)** : Commit `d976b1b` déjà poussé par Souleymane, en attente d'ouverture de PR.

---

### 3.2 Grille de Vérification pour les Pull Requests

#### US-01 : Titre seul (`TSouleymane`)
- [x] Le titre ne peut pas être null, vide ou composé uniquement d'espaces.
- [x] Message d'erreur clair et possibilité de réesayer ou annuler (`annuler`).
- [x] La tâche reçoit un identifiant unique auto-incrémenté.
- [x] La priorité par défaut est `NORMALE`, l'échéance est `null`, le statut est `A_FAIRE`.

#### US-02 : Priorité à l'ajout (`Djela7`)
- [x] L'utilisateur peut saisir `1`, `2`, `3` ou `Basse`, `Normale`, `Élevée` (insensible à la casse).
- [x] Une touche Entrée sans saisie sélectionne automatiquement `NORMALE`.
- [x] Une valeur inconnue (ex: "5", "Urgent") est refusée avec un message d'erreur et une invite à recommencer.

#### US-03 : Échéance à l'ajout (`TSouleymane`)
- [x] Le format strict attendu est `AAAA-MM-JJ` (ex. `2026-11-15`).
- [x] Les dates passées sont acceptées.
- [x] Les dates impossibles (ex. `2026-02-30`) sont rejetées avec message explicite.
- [x] Une touche Entrée sans saisie laisse la tâche sans échéance (`null`).

#### US-04 : Marquer comme terminée (`Djela7`)
- [x] Si l'ID existe et que le statut est `A_FAIRE` ou `EN_COURS`, le statut passe à `TERMINEE`.
- [x] Si la tâche est déjà `TERMINEE`, affichage d'un message informatif sans altérer la tâche.
- [x] Si l'ID n'existe pas, message d'erreur explicite.

#### US-05 : Modifier la priorité (`ygseven`)
- [x] Modification effective pour un ID existant vers `BASSE`, `NORMALE` ou `ELEVEE`.
- [x] Rejet des priorités invalides sans altérer la priorité existante.
- [x] Avertissement clair si l'ID est inconnu.

#### US-06 : Attribuer ou modifier l'échéance (`ygseven`)
- [x] Mise à jour effective avec une date valide au format `AAAA-MM-JJ`.
- [x] Rejet des dates invalides avec conservation de l'ancienne échéance.
- [x] Avertissement clair si l'ID est inconnu.

#### US-09 : Rechargement automatique (`serignefalloud079`)
- [x] Au démarrage de l'application, les tâches du fichier `data/taches.csv` sont rechargées dans le gestionnaire.
- [x] Si le fichier n'existe pas encore, démarrage silencieux avec 0 tâche sans lever d'exception.
- [x] Affichage d'un résumé détaillé des tâches rechargées ventilé par statut (`À faire`, `En cours`, `Terminées`).

#### US-10 : Continuité des identifiants (`serignefalloud079`)
- [x] Après rechargement de tâches existantes (ex. IDs 1, 2, 5), la prochaine tâche créée reçoit l'ID 6 (strictement supérieur au max existant).
- [x] Aucun conflit ou écrasement d'identifiant possible lors de cycles successifs de redémarrage.
- [x] Détection des identifiants dupliqués dans le fichier CSV : levée immédiate d'une `FichierCorrompuException` pour préserver l'intégrité des données.

#### US-12 : Signalement des échecs d'écriture (`Djela7`, `TSouleymane`)
- [x] Si l'écriture sur le disque échoue (droits d'accès restreints, support protégé, chemin erroné), avertir explicitement l'utilisateur.
- [x] Aucun message de succès ne doit être affiché si l'opération a échoué.

---

## 4. Synthèse Globale de Validation (Mini-Projet 1)
Toutes les **12 User Stories** du projet TaskFlow ont été implémentées, testées selon la grille d'acceptation et intégrées avec succès dans la branche principale `main` via des Pull Requests unitaires dédiées.

---

## 5. Vérifications du Mini-Projet 2 : Qualité du Code, Build & Dépendances

Conformément à la section 8 du mandat du mini-projet 2, la couverture minimale des vérifications comporte 9 scénarios explicites :

| N° | Scénario | Données utilisées | Résultat attendu | Résultat observé | Conclusion |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **1** | **Non-régression** | Tous les scénarios de `verification/scenarios/` (`scenario_01` à `scenario_06`) | Sortie strictement identique à la référence `v1.0.0` (`diff` vide) après chaque refactoring et à la livraison. | `.\verification\rejouer.ps1` : **6/6 scénarios réussis, 0 échec** (sorties strictement identiques). | Validé |
| **2** | **Données v1.0.0** | Fichier `data/taches.csv` issu de `v1.0.0` (9 tâches) | Le fichier généré sous v1.0.0 est rechargé intégralement sans perte ni altération. | 9 tâches rechargées intégralement au démarrage du Fat-JAR (`logs/taskflow.log` : `9 tâche(s) rechargée(s)`). | Validé |
| **3** | **Construction clone neuf** | Build complet via Maven Wrapper (`.\mvnw.cmd clean package`) | `./mvnw clean package` réussit sans installation préalable de Maven ; le Fat-JAR est produit. | `BUILD SUCCESS` : génération de `target/taskflow-1.1.0.jar` (~19,6 Mio) avec `maven-shade-plugin:3.6.1`. | Validé |
| **4** | **JAR de la release** | Fat-JAR autonome `target/taskflow-1.1.0.jar` exécuté dans un dossier isolé | L'application démarre et s'exécute correctement avec la commande `java -jar ...` avec seulement Java installé. | Exécution autonome validée (`Code=0`), menu fonctionnel, chargement CSV et export Excel opérationnels. | Validé |
| **5** | **Export nominal Excel** | 9 tâches rechargées depuis `data/taches.csv` via le Fat-JAR (option 10) | Le fichier `.xlsx` s'ouvre dans Excel/LibreOffice avec la ligne d'en-tête et toutes les tâches. | Classeur `data/taches.xlsx` généré (3 982 octets, en-têtes en gras + 9 tâches), `stderr` vide. | Validé |
| **6** | **Export liste vide** | Liste de 0 tâche via le Fat-JAR (option 10) | Le comportement documenté est respecté (classeur valide avec en-têtes seuls et message clair). | Classeur `data/taches.xlsx` généré (3 496 octets, en-têtes seuls), confirmation de 0 tâche exportée. | Validé |
| **7** | **Échec d'export** | Chemin vers un dossier inexistant (`dossier_inexistant_xyz/out.xlsx`) via le Fat-JAR | Message d'erreur explicite à l'écran, journalisation `ERROR` avec exception sans chemin exposé, aucun succès annoncé. | Message d'erreur affiché, `ERROR` + `java.io.IOException` consignés dans `logs/taskflow.log` sans exposer le chemin. | Validé |
| **8** | **Journalisation (logs)** | Script `.\verification\tester_journalisation.ps1` + exécution du Fat-JAR | Événements consignés dans `logs/taskflow.log` en UTF-8, sans titre ni chemin ; console propre. | **18/18 vérifications OK** : format `date niveau classe - message`, aucune donnée personnelle ni chemin consigné. | Validé |
| **9** | **Message Log4j** | Export Excel avec Apache POI depuis le Fat-JAR | Plus aucun avertissement Log4j n'apparaît dans la console lors de l'export (pont `log4j-to-slf4j` actif). | `ServicesResourceTransformer` + `log4j-to-slf4j` actifs dans le Fat-JAR : `stderr` strictement vide (0 octet). | Validé |

