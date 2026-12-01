# Dossier de Refactoring — TaskFlow (Mini-Projet 2)

## 1. Version de référence et filet de sécurité
- **Étiquette initiale :** `v1.0.0`
- **Scénarios rejouables :** Emplacement dans `verification/scenarios/`
- **Sorties de référence :** Emplacement dans `verification/references/`
- **Script d'exécution et de non-régression :**verification/rejouer.ps1 (PowerShell)
- **Règle observée :** Aucune modification de comportement observable permise lors des étapes de refactoring (`diff` strictement vide).



### 1.1 Version de référence

Le filet de sécurité utilise la version v1.0.0
de TaskFlow, correspondant à la fin du Mini-Projet 1 (commit `38e72f9`).
Le tag Git `v1.0.0` a été ancré sur ce commit de référence.

### 1.2 Scénarios de vérification

Six scénarios rejouables sont préparés dans
le dossier verification/scenarios/ :

- scenario_01.in : création d'une tâche avec titre seul.
- scenario_02.in : création avec priorité élevée.
- scenario_03.in : création avec échéance.
- scenario_04.in : marquage d'une tâche comme terminée.
- scenario_05.in : modification et retrait d'échéance.
- scenario_06.in : gestion d'une option invalide.

Chaque fichier .in contient les entrées console
à transmettre automatiquement à TaskFlow.

### 1.3 Sorties de référence

Les sorties attendues seront enregistrées dans :

verification/references/

Chaque scénario possède un fichier .out correspondant.
Les références devront être générées depuis le code
de la version v1.0.0, puis ajoutées au dépôt Git.

### 1.4 Automatisation des tests

Le script verification/rejouer.ps1 permet de :

- Compiler les sources Java.
- Exécuter les six scénarios.
- Isoler les données de chaque exécution.
- Comparer les sorties aux références.
- Signaler les différences éventuelles.

Commande de vérification :

.\verification\rejouer.ps1


### 1.5 Résultats des tests de non-régression

Version de référence : v1.0.0
Commit de référence : 38e72f9

Commande exécutée :
.\verification\rejouer.ps1

Résultats observés :
- Scénarios exécutés : 6
- Tests réussis : 6
- Tests échoués : 0
- Comparaison des sorties : identiques

Les six fichiers .out ont été générés à partir
de la version de référence v1.0.0.

Les six scénarios ont ensuite été rejoués sur
la version actuelle de TaskFlow.

Aucune différence de sortie console n'a été
détectée pour ces six scénarios.


---

## 2. Diagnostic des Mauvaises Odeurs (Section 3.2)

Au moins 6 mauvaises odeurs réparties sur au moins 4 types différents :

| Identifiant | Type d'odeur | Emplacement (commit `v1.0.0` / `38e72f9`) | Pourquoi c'est gênant (Conséquence concrète) | Refactoring prévu | PR associée |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **R1** | Couplage fort & Faible cohésion | `GestionnaireFichier.java` : `chargerTaches` (L114-L220), `parserLigneCsv` (L228-L250), `tacheVersLigneCsv` (L260-L270), `echapperChampCsv` (L273-L280) | La persistance CSV (parsing/échappement RFC 4180) est imbriquée avec les entrées/sorties sur disque, compliquant les tests et l'évolution du format. | Extract Class (`TaskCsvSerializer`) | [PR #44](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/44) |
| **R2** | Chaînes et nombres magiques | `GestionnaireFichier.java` (L28, L156), `SaisieUtilisateur.java` (`FORMAT_DATE` L14), `Main.java` (`main` `switch` L40-L74) | Le nombre de colonnes (`5`), les délimiteurs CSV, le format de date `"uuuu-MM-dd"` et les options du menu sont répétés en dur avec risques d'incohérences. | Replace Magic with Constant | [PR #47](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/47) |
| **R3** | Méthodes trop longues | `SaisieUtilisateur.java` : `ajouterTacheEcheanceInteractive` (L118-L152), `modifierEcheanceInteractive` (L308-L363) | Boucles de saisie, gestion des erreurs et conversions de dates sont regroupées dans des méthodes denses difficiles à lire et réutiliser. | Extract Method | [PR #49](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/49) |
| **R4** | Responsabilités mélangées | `Main.java` (`afficherMenu` L78-L91, `afficherResumeTaches` L100-L124), `SaisieUtilisateur.java` (`afficherTaches` L400-L432 et `System.out.println` dispersés) | L'affichage console est mêlé au contrôleur et à la saisie, empêchant de faire évoluer la présentation de façon centralisée. | Extract Class (`VueConsole`) | [PR #48](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/48) |
| **R5** | Noms mystérieux | `GestionnaireTaches.java` (`trouverTacheParId` L95, `chargerAutomatiquement` L236, `recalculerProchainId` L250-L251), `Main.java` (`afficherResumeTaches` L100-L105) | Identificateurs à une lettre (`t`) ou abrégés (`nbTaches`, `maxId`, `total`) nuisant à la compréhension immédiate. | Rename | [PR #43](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/43) |
| **R6** | Code dupliqué | `SaisieUtilisateur.java` : `marquerTermineeInteractive` (L183-L212), `retirerEcheanceInteractive` (L221-L253), `modifierPrioriteInteractive` (L262-L282), `modifierEcheanceInteractive` (L308-L328) | La demande d'identifiant, la gestion de l'annulation, le parsing entier et la recherche de tâche sont copiés-collés dans 4 méthodes. | Extract Method / Unify Validation | [PR #45](https://github.com/fadelilyas01/TaskFlow-INF1763---01-Groupe--2/pull/45) |

---

## 3. Traces Avant / Après des Refactorings (Section 3.5)

*(Chaque extrait documente le code avant, le code après, le lien vers la PR correspondante et ce que le changement facilite pour la suite).*

### 3.1 Refactoring R1 — Séparation de la persistance CSV
- **Lien vers la Pull Request :** PR #44
- **Avant :**
```java
// Dans GestionnaireFichier.java (v1.0.0) : E/S disque mélangées avec sérialisation/désérialisation CSV
public void sauvegarderTaches(List<Tache> taches, String cheminCible) throws IOException {
    // ...
    for (Tache tache : taches) {
        writer.write(tacheVersLigneCsv(tache));
        writer.newLine();
    }
}

public List<String> parserLigneCsv(String ligne) { /* parsing RFC 4180 dans la classe fichier */ }
public String tacheVersLigneCsv(Tache tache) { /* conversion tâche -> chaîne CSV */ }
```
- **Après :**
```java
// Classe dédiée TaskCsvSerializer.java à responsabilité unique :
public final class TaskCsvSerializer {
    public static String tacheVersLigneCsv(Tache tache) { ... }
    public static Tache parserLigneVersTache(String ligne, int noLigne, String cheminFichier, Set<Integer> idsVus) throws FichierCorrompuException { ... }
    public static List<String> parserLigneCsv(String ligne) { ... }
    public static String echapperChampCsv(String texte) { ... }
}

// Dans GestionnaireFichier.java : délégation pure
writer.write(TaskCsvSerializer.tacheVersLigneCsv(tache));
Tache tache = TaskCsvSerializer.parserLigneVersTache(ligne, noLigne, cheminCible, idsVus);
```
- **Ce que le changement facilite pour la suite :** Permet d'isoler le format de stockage (CSV, JSON, base de données) sans modifier la logique métier ni la gestion des fichiers sur disque.

---

### 3.2 Refactoring R2 — Élimination des chaînes et valeurs magiques
- **Lien vers la Pull Request :** PR #47
- **Refactorings appliqués :** Replace Magic Number with Symbolic Constant, Replace Magic String with Symbolic Constant.
- **Avant :**
```java
// Dans TaskCsvSerializer.java : nombre magique 5 et délimiteurs en dur
if (colonnes.size() != 5) { ... }
if (c == '"') { ... } else if (c == ',' && !inQuotes) { ... }

// Dans SaisieUtilisateur.java : duplication du format de date
private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

// Dans Main.java : options du menu en chaînes magiques brutes
switch (choix) {
    case "1": ...
    case "0": ...
}
```
- **Après :**
```java
// Dans TaskCsvSerializer.java : constantes explicites
public static final int NB_COLONNES_CSV = 5;
private static final char SEPARATEUR_CAR = ',';
private static final char GUILLEMET = '"';

// Dans SaisieUtilisateur.java : réutilisation de la constante unique du sérialiseur
private static final DateTimeFormatter FORMAT_DATE = TaskCsvSerializer.FORMAT_DATE;

// Dans Main.java : constantes symboliques pour les options
private static final String OPTION_AJOUTER_TITRE = "1";
private static final String OPTION_QUITTER = "0";
switch (choix) {
    case OPTION_AJOUTER_TITRE: ...
    case OPTION_QUITTER: ...
}
```
- **Ce que le changement facilite pour la suite :** Centralise la configuration des délimiteurs, des formats de données et des options du menu à un emplacement unique, éliminant les risques de divergences ou d'incohérences lors de l'évolution du format CSV ou du menu.

---

### 3.3 Refactoring R3 — Extraction de méthodes et découpage des méthodes trop longues
- **Lien vers la Pull Request :** PR #49
- **Refactorings appliqués :** Extract Method, Introduce Parameter Object / Record (`ResultatSaisieDate`), Decompose Conditional / Loop.
- **Avant :**
```java
// Dans SaisieUtilisateur.java (v1.0.0) : méthodes longues combinant saisie, boucles while infinies, parsing et gestion d'erreurs
public Tache ajouterTacheEcheanceInteractive(GestionnaireTaches gestionnaire) {
    String titre = demanderTitre();
    if (titre == null) {
        vue.afficherAjoutAnnule();
        return null;
    }

    LocalDate echeance;
    while (true) {
        vue.afficherInviteEcheance();
        String saisie = scanner.nextLine();
        if (estAnnulation(saisie)) {
            vue.afficherAjoutAnnule();
            return null;
        }
        if (saisie.trim().isEmpty()) {
            echeance = null;
            break;
        }
        try {
            echeance = LocalDate.parse(saisie.trim(), FORMAT_DATE);
            break;
        } catch (DateTimeParseException e) {
            vue.afficherErreurDate();
        }
    }
    Tache tache = gestionnaire.ajouterTache(titre, echeance);
    vue.afficherTacheAjoutee(tache.getId());
    return tache;
}
```
- **Après :**
```java
// Découpage en méthodes modulaires à responsabilité unique :
// 1. Extraction du parsing de date strict
public LocalDate parserDate(String saisieTexte) throws DateTimeParseException {
    return LocalDate.parse(saisieTexte.trim(), FORMAT_DATE);
}

// 2. Extraction de la boucle de saisie d'échéance optionnelle avec type scellé ResultatSaisieDate
public ResultatSaisieDate demanderDateOptionnelle() {
    while (true) {
        vue.afficherInviteEcheance();
        String saisie = scanner.nextLine();
        if (estAnnulation(saisie)) return ResultatSaisieDate.annuler();
        if (saisie.trim().isEmpty()) return ResultatSaisieDate.avecDate(null);
        try {
            return ResultatSaisieDate.avecDate(parserDate(saisie));
        } catch (DateTimeParseException e) {
            vue.afficherErreurDate();
        }
    }
}

// 3. Extraction de la méthode de saisie obligatoire pour modification d'échéance
public LocalDate demanderDateValide() { ... }

// 4. Méthode interactive épurée orchestrant l'enchaînement sans boucles imbriquées
public Tache ajouterTacheEcheanceInteractive(GestionnaireTaches gestionnaire) {
    String titre = demanderTitreValide();
    if (titre == null) {
        vue.afficherAjoutAnnule();
        return null;
    }
    ResultatSaisieDate resultatDate = demanderDateOptionnelle();
    if (resultatDate.estAnnule()) {
        vue.afficherAjoutAnnule();
        return null;
    }
    Tache tache = gestionnaire.ajouterTache(titre, resultatDate.date());
    vue.afficherTacheAjoutee(tache.getId());
    return tache;
}
```
- **Ce que le changement facilite pour la suite :** Réduit considérablement la complexité cyclomatique des méthodes de saisie. Chaque sous-étape (saisie du titre, demande de date, parsing, validation de priorité) devient isolée, réutilisable et testable unitairement sans dépendre du flux complet de l'application console.

---

### 3.4 Refactoring R4 — Séparation de la vue console
- **Lien vers la Pull Request :** PR #48
- **Refactorings appliqués :** Extract Class (`VueConsole`), Move Method (`afficherMenu`, `afficherResumeTaches`, `afficherTaches`), Extract Method (une méthode par message).
- **Avant :**
```java
// Dans SaisieUtilisateur.java : décision et texte affiché mélangés
Tache tache = gestionnaire.ajouterTache(titre);
System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + tache.getId() + ".");
return tache;
```
- **Après :**
```java
// Dans SaisieUtilisateur.java : saisie et enchaînement seulement
Tache tache = gestionnaire.ajouterTache(titre);
vue.afficherTacheAjoutee(tache.getId());
return tache;

// Dans VueConsole.java : tout le texte destiné à l'utilisateur
public void afficherTacheAjoutee(int id) {
    System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + id + ".");
}
```
- **Ce que le changement facilite pour la suite :** Les textes, les menus et le tableau se modifient dans une seule classe. `Main` et `SaisieUtilisateur` n'appellent plus `System.out` ni `System.err`.
- **Vérification :** les six scénarios ont été rejoués après chaque pas avec `verification/rejouer.sh` (aucune différence).

---

### 3.5 Refactoring R5 — Renommage explicite des identificateurs et méthodes
- **Lien vers la Pull Request :** PR #43
- **Refactorings appliqués :** Rename Variable, Rename Parameter.
- **Avant :**
```java
// Dans GestionnaireTaches.java : variables courtes ou ambiguës
for (Tache t : taches) {
    if (t.getId() == id) { return t; }
}
Tache tache = trouverTacheParId(id);
int maxId = 0;

// Dans VueConsole.java : paramètres génériques et noms à une lettre
public void afficherResumeTaches(List<Tache> taches, int total) {
    for (Tache t : taches) { ... }
}
```
- **Après :**
```java
// Dans GestionnaireTaches.java : noms de variables clairs et auto-descriptifs
for (Tache tacheCourante : taches) {
    if (tacheCourante.getId() == id) { return tacheCourante; }
}
Tache tacheTrouvee = trouverTacheParId(id);
int identifiantMaximum = 0;

// Dans VueConsole.java / Main.java : intention immédiatement lisible
public void afficherResumeTaches(List<Tache> taches, int nombreTotalTaches) {
    int nombreTachesAFaire = 0;
    for (Tache tacheCourante : taches) { ... }
}
```
- **Ce que le changement facilite pour la suite :** Améliore la lisibilité globale du code et facilite la maintenance en explicitant le rôle de chaque variable sans ambiguïté.

---

### 3.6 Refactoring R6 — Élimination du code dupliqué
- **Lien vers la Pull Request :** PR #45
- **Avant :**
```java
// Dans SaisieUtilisateur.java : blocs répétés à l'identique dans marquerTerminee, retirerEcheance, modifierPriorite, modifierEcheance
System.out.print("Entrez l'identifiant... : ");
String saisie = scanner.nextLine();
if (estAnnulation(saisie)) { return false; }
int id = Integer.parseInt(saisie.trim());
Tache tache = gestionnaire.trouverTacheParId(id);
if (tache == null) { System.out.println("Erreur : Aucune tâche trouvée..."); return false; }
```
- **Après :**
```java
// Méthode helper unifiée dans SaisieUtilisateur.java :
public Tache demanderEtValiderTacheExistante(GestionnaireTaches gestionnaire, String messagePrompt) {
    System.out.print(messagePrompt);
    String saisie = scanner.nextLine();
    if (estAnnulation(saisie)) { System.out.println("Opération annulée."); return null; }
    try {
        int id = Integer.parseInt(saisie.trim());
        Tache tache = gestionnaire.trouverTacheParId(id);
        if (tache == null) { System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + "."); return null; }
        return tache;
    } catch (NumberFormatException e) {
        System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
        return null;
    }
}

// Méthode de validation unifiée dans GestionnaireTaches.java :
public Tache validerTacheExistante(int id) { ... }
```
- **Ce que le changement facilite pour la suite :** Réduit de plus de 80 lignes le code redondant, centralise le traitement des erreurs de saisie d'identifiants et simplifie l'ajout de nouvelles opérations interactives.

