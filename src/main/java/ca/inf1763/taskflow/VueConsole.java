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
}
