package ca.inf1763.taskflow;

import java.util.List;

/**
 * Vue console de TaskFlow : formate et affiche les menus, tableaux, bannières
 * et messages destinés à l'utilisateur (Refactoring R4 : Extract Class).
 */
public class VueConsole {

    public void afficherMenu() {
        System.out.println("\n----------------- Menu TaskFlow -----------------");
        System.out.println(" 1. Ajouter une tâche (titre seul)");
        System.out.println(" 2. Ajouter une tâche (avec priorité)");
        System.out.println(" 3. Ajouter une tâche (avec échéance)");
        System.out.println(" 4. Afficher la liste des tâches");
        System.out.println(" 5. Marquer une tâche comme terminée");
        System.out.println(" 6. Modifier la priorité d'une tâche");
        System.out.println(" 7. Modifier/attribuer l'échéance d'une tâche");
        System.out.println(" 8. Retirer l'échéance d'une tâche");
        System.out.println(" 9. Sauvegarder les tâches dans le fichier local");
        System.out.println(" 0. Quitter");
        System.out.println("-------------------------------------------------");
    }

    public void afficherInviteChoix() {
        System.out.print("Choisissez une option (0-9) : ");
    }

    public void afficherAuRevoir() {
        System.out.println("\nMerci d'avoir utilisé TaskFlow. Au revoir !");
    }

    public void afficherOptionInvalide() {
        System.out.println("Option invalide. Veuillez saisir un chiffre entre 0 et 9.");
    }

    public void afficherDonneesRechargees(int nbTaches) {
        System.out.println("Données rechargées avec succès : " + nbTaches + " tâche(s) présente(s).");
    }

    public void afficherDemarrageSansDonnees() {
        System.out.println("Aucune donnée préexistante : démarrage avec une liste de tâches vide.");
    }

    public void afficherBanniereDemarrage() {
        System.out.println("=== TaskFlow démarré avec succès ===");
    }

    public void afficherFichierCorrompu(String cause) {
        System.err.println("ERREUR CRITIQUE [US-11] : Le fichier de données est corrompu ou mal formé.");
        System.err.println("Cause : " + cause);
        System.err.println("Interruption immédiate du démarrage pour préserver l'intégrité de vos données.");
    }

    public void afficherErreurAccesFichier(String detail) {
        System.err.println("Erreur d'accès au fichier de données : " + detail);
    }

    /**
     * Affiche un résumé statistique des tâches rechargées selon leur statut (US-09).
     * Contribution de Serigne Fallou : enrichissement visuel du démarrage de l'application.
     *
     * @param taches les tâches rechargées.
     * @param total  le nombre total de tâches rechargées.
     */
    public void afficherResumeTaches(List<Tache> taches, int total) {
        int aFaire = 0;
        int enCours = 0;
        int terminees = 0;

        for (Tache t : taches) {
            switch (t.getStatut()) {
                case A_FAIRE:
                    aFaire++;
                    break;
                case EN_COURS:
                    enCours++;
                    break;
                case TERMINEE:
                    terminees++;
                    break;
            }
        }

        System.out.println("=== Résumé des tâches rechargées ===");
        System.out.println("À faire   : " + aFaire);
        System.out.println("En cours  : " + enCours);
        System.out.println("Terminées : " + terminees);
        System.out.println("Total     : " + total);
    }

    /**
     * Affiche l'ensemble des tâches sous forme d'un tableau structuré et lisible en console.
     *
     * @param taches les tâches à afficher.
     */
    public void afficherTaches(List<Tache> taches) {
        if (taches.isEmpty()) {
            System.out.println("\nAucune tâche enregistrée pour le moment.");
            return;
        }

        System.out.println("\n=========================================================================================");
        System.out.printf("%-6s | %-12s | %-10s | %-12s | %s%n", "ID", "STATUT", "PRIORITÉ", "ÉCHÉANCE", "TITRE");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Tache t : taches) {
            String echeanceStr = (t.getEcheance() != null) ? t.getEcheance().toString() : "-";
            System.out.printf("#%-5d | %-12s | %-10s | %-12s | %s%n",
                    t.getId(),
                    t.getStatut(),
                    t.getPriorite(),
                    echeanceStr,
                    t.getTitre());
        }
        System.out.println("=========================================================================================");
        System.out.println("Total : " + taches.size() + " tâche(s) répertoriée(s).\n");
    }

    public void afficherInvitePriorite() {
        System.out.print("Priorité (1: Basse, 2: Normale, 3: Élevée, Entrée pour Normale, ou \"annuler\") : ");
    }

    public void afficherErreurPriorite() {
        System.out.println("Erreur : Priorité invalide. Veuillez saisir 1 (Basse), 2 (Normale), 3 (Élevée) ou taper \"annuler\".");
    }

    public void afficherInviteEcheance() {
        System.out.print("Échéance de la tâche (AAAA-MM-JJ, Entrée pour aucune, ou \"annuler\") : ");
    }

    public void afficherErreurDate() {
        System.out.println("Erreur : Date invalide. Utilisez le format AAAA-MM-JJ (ex. 2026-11-15).");
    }

    public void afficherInviteTitre() {
        System.out.print("Titre de la tâche (ou \"annuler\" pour abandonner) : ");
    }

    public void afficherErreurTitreVide() {
        System.out.println("Erreur : Le titre ne peut pas être vide. Veuillez réessayer ou taper \"annuler\".");
    }

    public void afficherInvite(String message) {
        System.out.print(message);
    }

    public void afficherErreurIdentifiantNonNumerique() {
        System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
    }

    public void afficherErreurTacheIntrouvable(int id) {
        System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + ".");
    }

    public void afficherInviteNouvelleEcheance() {
        System.out.print("Nouvelle échéance (AAAA-MM-JJ ou \"annuler\") : ");
    }

    public void afficherErreurDateVide() {
        System.out.println("Erreur : Veuillez saisir une date au format AAAA-MM-JJ (ex. 2026-11-15) ou taper \"annuler\".");
    }
}
