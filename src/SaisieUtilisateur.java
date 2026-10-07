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
     * Permet à l'utilisateur d'ajouter une nouvelle tâche en ne saisissant qu'un titre (US-01).
     * Le titre est redemandé tant qu'il est vide ou composé uniquement d'espaces ;
     * l'utilisateur peut taper "annuler" à tout moment pour abandonner l'ajout sans créer de tâche.
     *
     * @param gestionnaire le gestionnaire de tâches auquel ajouter la tâche.
     * @return la tâche créée, ou null si l'utilisateur a annulé.
     */
    public Tache ajouterTacheTitreInteractive(GestionnaireTaches gestionnaire) {
        while (true) {
            System.out.print("Titre de la tâche (ou \"annuler\" pour abandonner) : ");
            String saisie = scanner.nextLine();

            if (estAnnulation(saisie)) {
                System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
                return null;
            }

            if (saisie.trim().isEmpty()) {
                System.out.println("Erreur : Le titre ne peut pas être vide. Veuillez réessayer ou taper \"annuler\".");
                continue;
            }

            Tache tache = gestionnaire.ajouterTache(saisie.trim());
            System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + tache.getId() + ".");
            return tache;
        }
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
        try {
            int nbTaches = gestionnaireTaches.getTaches().size();
            gestionnaireTaches.sauvegarder(gestionnaireFichier);
            System.out.println("Sauvegarde réussie : " + nbTaches + " tâche(s) enregistrée(s) avec succès dans "
                    + gestionnaireFichier.getCheminFichier() + ".");
            return true;
        } catch (java.io.IOException e) {
            System.out.println("Erreur lors de la sauvegarde : " + e.getMessage());
            return false;
        }
    }
}
