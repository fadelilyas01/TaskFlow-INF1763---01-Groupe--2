import java.util.Scanner;

/**
 * Gère les interactions et saisies utilisateur en ligne de commande.
 */
public class SaisieUtilisateur {

    private static final String MOT_ANNULATION = "annuler";
    private final Scanner scanner;

    public SaisieUtilisateur() {
        this(new Scanner(System.in));
    }

    public SaisieUtilisateur(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Vérifie si la chaîne saisie correspond au mot-clé d'annulation.
     */
    public boolean estAnnulation(String saisie) {
        return saisie != null && saisie.trim().equalsIgnoreCase(MOT_ANNULATION);
    }

    /**
     * Permet à l'utilisateur de retirer l'échéance d'une tâche de manière interactive (US-07).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si l'échéance a été retirée avec succès, false sinon.
     */
    public boolean retirerEcheanceInteractive(GestionnaireTaches gestionnaire) {
        System.out.print("Entrez l'identifiant de la tâche pour retirer son échéance (ou \"annuler\") : ");
        String saisie = scanner.nextLine();

        if (estAnnulation(saisie)) {
            System.out.println("Opération annulée.");
            return false;
        }

        try {
            int id = Integer.parseInt(saisie.trim());
            Tache tache = gestionnaire.trouverTacheParId(id);

            if (tache == null) {
                System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + ".");
                return false;
            }

            if (tache.getEcheance() == null) {
                System.out.println("Information : La tâche #" + id + " n'avait déjà aucune échéance.");
                return true;
            }

            boolean succes = gestionnaire.retirerEcheance(id);
            if (succes) {
                System.out.println("Succès : L'échéance de la tâche #" + id + " (\"" + tache.getTitre() + "\") a été retirée avec succès.");
                return true;
            }
            return false;
        } catch (NumberFormatException e) {
            System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
            return false;
        }
    }

    /**
     * Déroule la commande explicite de sauvegarde des données (US-08).
     *
     * @param gestionnaireTaches  le gestionnaire contenant les tâches.
     * @param gestionnaireFichier le gestionnaire de fichier effectuant la persistance.
     * @return true si la sauvegarde a réussi, false sinon.
     */
    public boolean sauvegarderInteractive(GestionnaireTaches gestionnaireTaches, GestionnaireFichier gestionnaireFichier) {
        int nbTaches = gestionnaireTaches.getTaches().size();
        try {
            gestionnaireTaches.sauvegarder(gestionnaireFichier);
            System.out.println("Sauvegarde réussie : " + nbTaches + " tâche(s) enregistrée(s) avec succès dans "
                    + gestionnaireFichier.getCheminFichier() + ".");
            return true;
        } catch (java.io.FileNotFoundException e) {
            // Couvre les cas de permissions restreintes ou de chemin inaccessible/inexistant (US-12).
            System.out.println("Échec de la sauvegarde : impossible d'écrire dans \""
                    + gestionnaireFichier.getCheminFichier()
                    + "\" (permissions restreintes ou chemin invalide). Aucune tâche n'a été enregistrée.");
            System.out.println("Détail : " + e.getMessage());
            return false;
        } catch (java.io.IOException e) {
            // Toute autre erreur d'entrée/sortie survenue pendant l'écriture (US-12).
            System.out.println("Échec de la sauvegarde : une erreur d'entrée/sortie est survenue. "
                    + "Aucune tâche n'a été enregistrée.");
            System.out.println("Détail : " + e.getMessage());
            return false;
        }
    }
}
