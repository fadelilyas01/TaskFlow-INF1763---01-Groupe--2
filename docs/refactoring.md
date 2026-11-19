# Dossier de Refactoring — TaskFlow (Mini-Projet 2)

## 1. Filet de Sécurité (Section 3.1)
- **Étiquette initiale :** `v1.0.0`
- **Scénarios rejouables :** Emplacement dans `verification/scenarios/`
- **Sorties de référence :** Emplacement dans `verification/references/`
- **Script d'exécution et de non-régression :** `verification/rejouer.sh` (ou batch équivalent)
- **Règle observée :** Aucune modification de comportement observable permise lors des étapes de refactoring (`diff` strictement vide).

---

## 2. Diagnostic des Mauvaises Odeurs (Section 3.2)

Au moins 6 mauvaises odeurs réparties sur au moins 4 types différents :

| Identifiant | Type d'odeur | Emplacement (commit v1.0.0) | Pourquoi c'est gênant (Conséquence concrète) | Refactoring prévu | PR associée |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **R1** | Couplage fort & Faible cohésion | `GestionnaireFichier.java`, `GestionnaireTaches.java` | La persistance CSV est imbriquée avec la logique métier du domaine, compliquant les tests et l'évolution. | Extract Class (`TaskCsvSerializer`) | PR #... |
| **R2** | Chaînes et nombres magiques | `Tache.java`, `SaisieUtilisateur.java`, `Main.java` | Formats de dates `"yyyy-MM-dd"`, délimiteurs et libellés dupliqués en dur avec risques d'incohérences. | Replace Magic with Constant / Enum | PR #... |
| **R3** | Méthodes trop longues | `SaisieUtilisateur.java` | Boucles de saisie, gestion des erreurs et conversions regroupées dans des méthodes denses. | Extract Method | PR #... |
| **R4** | Responsabilités mélangées | `Main.java`, `SaisieUtilisateur.java` | Multiples `System.out.println` éparpillés au lieu d'une interface de présentation unifiée. | Extract Class (`VueConsole`) | PR #... |
| **R5** | Noms mystérieux | `GestionnaireTaches.java`, `Tache.java` | Identificateurs à une lettre ou paramètres ambigus nuisant à la compréhension immédiate. | Rename | PR #... |
| **R6** | Code dupliqué | `GestionnaireTaches.java`, `SaisieUtilisateur.java` | Logique de validation d'existence et de recherche de tâche répétée dans plusieurs méthodes. | Extract Method / Unify Validation | PR #... |

---

## 3. Traces Avant / Après des Refactorings (Section 3.5)

*(Chaque extrait documente le code avant, le code après, le lien vers la PR correspondante et ce que le changement facilite pour la suite).*

### 3.1 Refactoring R1 — Séparation de la persistance CSV
- **Lien vers la Pull Request :** PR #...
- **Avant :**
```java
// Extrait du code v1.0.0 avant refactoring
```
- **Après :**
```java
// Extrait du code après extraction de classe
```
- **Ce que le changement facilite pour la suite :** Permet d'isoler le format de stockage (CSV, JSON, base de données) sans modifier la logique métier.

---

### 3.2 Refactoring R2 — Élimination des chaînes et valeurs magiques
- **Lien vers la Pull Request :** PR #...
- **Avant :**
```java
// Valeurs magiques dispersées
```
- **Après :**
```java
// Constantes typées et centralisées
```
- **Ce que le changement facilite pour la suite :** Facilite la maintenance et l'internationalisation éventuelle en modifiant la constante à un endroit unique.

---

### 3.3 Refactoring R3 — Extraction de méthodes
- **Lien vers la Pull Request :** PR #...
- **Avant :**
```java
// Méthode longue combinant saisie et validation
```
- **Après :**
```java
// Méthodes courtes ciblées à responsabilité unique
```
- **Ce que le changement facilite pour la suite :** Améliore la lisibilité et rend chaque sous-étape testable unitairement.

---

### 3.4 Refactoring R4 — Séparation de la vue console
- **Lien vers la Pull Request :** PR #...
- **Avant :**
```java
// Affichages directs dans le contrôleur de saisie
```
- **Après :**
```java
// Appel via une classe Vue dédiée
```
- **Ce que le changement facilite pour la suite :** Prépare l'application à un découplage complet entre l'IHM et le modèle.
