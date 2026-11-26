package ca.inf1763.taskflow;

/**
 * Point d'entrée principal de l'application TaskFlow.
 */
public class Main {

    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        GestionnaireFichier gestionnaireFichier = new GestionnaireFichier();
        GestionnaireTaches gestionnaireTaches = new GestionnaireTaches();

        VueConsole vue = new VueConsole();
        SaisieUtilisateur saisieUtilisateur = new SaisieUtilisateur(scanner, vue);

        // US-11 & US-09 : Rechargement des données et vérification de conformité
        try {
            int nbTaches = gestionnaireTaches.chargerAutomatiquement(gestionnaireFichier);
            if (nbTaches > 0) {
                vue.afficherDonneesRechargees(nbTaches);
                vue.afficherResumeTaches(gestionnaireTaches.getTaches(), nbTaches);
            } else {
                vue.afficherDemarrageSansDonnees();
            }
        } catch (FichierCorrompuException e) {
            vue.afficherFichierCorrompu(e.getMessage());
            return;
        } catch (Exception e) {
            vue.afficherErreurAccesFichier(e.getMessage());
            return;
        }

        vue.afficherBanniereDemarrage();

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
                    vue.afficherTaches(gestionnaireTaches.getTaches());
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
}
