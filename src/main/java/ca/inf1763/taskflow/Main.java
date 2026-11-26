package ca.inf1763.taskflow;

/**
 * Point d'entrée principal de l'application TaskFlow.
 */
public class Main {

    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        GestionnaireFichier gestionnaireFichier = new GestionnaireFichier();
        GestionnaireTaches gestionnaireTaches = new GestionnaireTaches();
        SaisieUtilisateur saisieUtilisateur = new SaisieUtilisateur(scanner);

        VueConsole vue = new VueConsole();

        // US-11 & US-09 : Rechargement des données et vérification de conformité
        try {
            int nbTaches = gestionnaireTaches.chargerAutomatiquement(gestionnaireFichier);
            if (nbTaches > 0) {
                System.out.println("Données rechargées avec succès : " + nbTaches + " tâche(s) présente(s).");
                afficherResumeTaches(gestionnaireTaches, nbTaches);
            } else {
                System.out.println("Aucune donnée préexistante : démarrage avec une liste de tâches vide.");
            }
        } catch (FichierCorrompuException e) {
            System.err.println("ERREUR CRITIQUE [US-11] : Le fichier de données est corrompu ou mal formé.");
            System.err.println("Cause : " + e.getMessage());
            System.err.println("Interruption immédiate du démarrage pour préserver l'intégrité de vos données.");
            return;
        } catch (Exception e) {
            System.err.println("Erreur d'accès au fichier de données : " + e.getMessage());
            return;
        }

        System.out.println("=== TaskFlow démarré avec succès ===");

        boolean continuer = true;

        while (continuer) {
            vue.afficherMenu();
            vue.afficherInviteChoix();
            String choix = scanner.nextLine().trim();

            switch (choix) {
                case "1":
                    saisieUtilisateur.ajouterTacheTitreInteractive(gestionnaireTaches);
                    break;
                case "2":
                    saisieUtilisateur.ajouterTachePrioriteInteractive(gestionnaireTaches);
                    break;
                case "3":
                    saisieUtilisateur.ajouterTacheEcheanceInteractive(gestionnaireTaches);
                    break;
                case "4":
                    saisieUtilisateur.afficherTaches(gestionnaireTaches);
                    break;
                case "5":
                    saisieUtilisateur.marquerTermineeInteractive(gestionnaireTaches);
                    break;
                case "6":
                    saisieUtilisateur.modifierPrioriteInteractive(gestionnaireTaches);
                    break;
                case "7":
                    saisieUtilisateur.modifierEcheanceInteractive(gestionnaireTaches);
                    break;
                case "8":
                    saisieUtilisateur.retirerEcheanceInteractive(gestionnaireTaches);
                    break;
                case "9":
                    saisieUtilisateur.sauvegarderInteractive(gestionnaireTaches, gestionnaireFichier);
                    break;
                case "0":
                    vue.afficherAuRevoir();
                    continuer = false;
                    break;
                default:
                    vue.afficherOptionInvalide();
            }
        }
    }

    /**
     * Affiche un résumé statistique des tâches rechargées selon leur statut (US-09).
     * Contribution de Serigne Fallou : enrichissement visuel du démarrage de l'application.
     *
     * @param gestionnaireTaches le gestionnaire contenant les tâches rechargées.
     * @param total              le nombre total de tâches rechargées.
     */
    private static void afficherResumeTaches(GestionnaireTaches gestionnaireTaches, int total) {
        int aFaire = 0;
        int enCours = 0;
        int terminees = 0;

        for (Tache t : gestionnaireTaches.getTaches()) {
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
