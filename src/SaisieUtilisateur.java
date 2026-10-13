import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

/**
 * Gère les interactions et saisies utilisateur en ligne de commande.
 */
public class SaisieUtilisateur {

    private static final String MOT_ANNULATION = "annuler";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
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
        String titre = demanderTitre();
        if (titre == null) {
            System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
            return null;
        }

        Tache tache = gestionnaire.ajouterTache(titre);
        System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + tache.getId() + ".");
        return tache;
    }

    /**
     * Demande la priorité de la tâche en console (US-02).
     * Accepte 1/Basse, 2/Normale, 3/Élevée (insensible à la casse).
     * Une entrée vide (Entrée seule) sélectionne la priorité NORMALE par défaut.
     * L'utilisateur peut taper "annuler" pour interrompre l'opération.
     *
     * @return la priorité choisie, ou null si l'utilisateur a annulé.
     */
    public Tache.Priorite demanderPriorite() {
        while (true) {
            System.out.print("Priorité (1: Basse, 2: Normale, 3: Élevée, Entrée pour Normale, ou \"annuler\") : ");
            String saisie = scanner.nextLine();

            if (estAnnulation(saisie)) {
                return null;
            }

            if (saisie.trim().isEmpty()) {
                return Tache.Priorite.NORMALE;
            }

            try {
                return Tache.Priorite.fromString(saisie.trim());
            } catch (IllegalArgumentException e) {
                System.out.println("Erreur : Priorité invalide. Veuillez saisir 1 (Basse), 2 (Normale), 3 (Élevée) ou taper \"annuler\".");
            }
        }
    }

    /**
     * Permet à l'utilisateur d'ajouter une nouvelle tâche en spécifiant son titre et sa priorité (US-02).
     * Si l'utilisateur appuie sur Entrée à la priorité, la valeur NORMALE est appliquée par défaut.
     * L'utilisateur peut annuler à tout moment (au titre ou à la priorité).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return la tâche créée, ou null si annulé.
     */
    public Tache ajouterTachePrioriteInteractive(GestionnaireTaches gestionnaire) {
        String titre = demanderTitre();
        if (titre == null) {
            System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
            return null;
        }

        Tache.Priorite priorite = demanderPriorite();
        if (priorite == null) {
            System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
            return null;
        }

        Tache tache = gestionnaire.ajouterTache(titre, priorite);
        System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + tache.getId() + " (priorité : " + tache.getPriorite() + ").");
        return tache;
    }

    /**
     * Permet à l'utilisateur d'ajouter une nouvelle tâche avec un titre et une échéance (US-03).
     * L'échéance est optionnelle : une entrée vide (Entrée seule) signifie qu'aucune échéance
     * n'est définie. Un format incorrect ou une date impossible (ex. 2026-02-30) est refusé et
     * redemandé ; l'utilisateur peut taper "annuler" à tout moment pour abandonner l'ajout.
     *
     * @param gestionnaire le gestionnaire de tâches auquel ajouter la tâche.
     * @return la tâche créée, ou null si l'utilisateur a annulé.
     */
    public Tache ajouterTacheEcheanceInteractive(GestionnaireTaches gestionnaire) {
        String titre = demanderTitre();
        if (titre == null) {
            System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
            return null;
        }

        LocalDate echeance;
        while (true) {
            System.out.print("Échéance de la tâche (AAAA-MM-JJ, Entrée pour aucune, ou \"annuler\") : ");
            String saisie = scanner.nextLine();

            if (estAnnulation(saisie)) {
                System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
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
                System.out.println("Erreur : Date invalide. Utilisez le format AAAA-MM-JJ (ex. 2026-11-15).");
            }
        }

        Tache tache = gestionnaire.ajouterTache(titre, echeance);
        System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + tache.getId() + ".");
        return tache;
    }

    /**
     * Demande un titre de tâche en console. Redemande tant que le titre est vide ou composé
     * uniquement d'espaces ; l'utilisateur peut taper "annuler" pour abandonner.
     *
     * @return le titre saisi (débarrassé des espaces superflus), ou null si annulé.
     */
    private String demanderTitre() {
        while (true) {
            System.out.print("Titre de la tâche (ou \"annuler\" pour abandonner) : ");
            String saisie = scanner.nextLine();

            if (estAnnulation(saisie)) {
                return null;
            }

            if (saisie.trim().isEmpty()) {
                System.out.println("Erreur : Le titre ne peut pas être vide. Veuillez réessayer ou taper \"annuler\".");
                continue;
            }

            return saisie.trim();
        }
    }

    /**
     * Permet à l'utilisateur de marquer une tâche comme terminée de manière interactive (US-04).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si le statut a été mis à jour ou si elle était déjà terminée, false en cas d'erreur ou d'annulation.
     */
    public boolean marquerTermineeInteractive(GestionnaireTaches gestionnaire) {
        System.out.print("Entrez l'identifiant de la tâche à marquer comme terminée (ou \"annuler\") : ");
        String saisie = scanner.nextLine();

        if (estAnnulation(saisie)) {
            System.out.println("Opération annulée.");
            return false;
        }

        try {
            int id = Integer.parseInt(saisie.trim());
            Tache tache = gestionnaire.trouverTacheParId(id);

            GestionnaireTaches.ResultatMarquageTerminee resultat = gestionnaire.marquerTerminee(id);
            switch (resultat) {
                case SUCCES:
                    System.out.println("Succès : La tâche #" + id + " (\"" + tache.getTitre() + "\") a été marquée comme terminée.");
                    return true;
                case DEJA_TERMINEE:
                    System.out.println("Information : La tâche #" + id + " (\"" + tache.getTitre() + "\") est déjà marquée comme terminée.");
                    return true;
                case INTROUVABLE:
                default:
                    System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + ".");
                    return false;
            }
        } catch (NumberFormatException e) {
            System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
            return false;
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
     * Permet à l'utilisateur de modifier la priorité d'une tâche existante de manière interactive (US-05).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si la priorité a été modifiée avec succès, false sinon.
     */
    public boolean modifierPrioriteInteractive(GestionnaireTaches gestionnaire) {
        System.out.print("Entrez l'identifiant de la tâche pour modifier sa priorité (ou \"annuler\") : ");
        String saisieId = scanner.nextLine();

        if (estAnnulation(saisieId)) {
            System.out.println("Opération annulée.");
            return false;
        }

        int id;
        try {
            id = Integer.parseInt(saisieId.trim());
        } catch (NumberFormatException e) {
            System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
            return false;
        }

        Tache tache = gestionnaire.trouverTacheParId(id);
        if (tache == null) {
            System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + ".");
            return false;
        }

        System.out.println("Tâche sélectionnée : #" + id + " (\"" + tache.getTitre() + "\") - Priorité actuelle : " + tache.getPriorite());
        Tache.Priorite nouvellePriorite = demanderPriorite();
        if (nouvellePriorite == null) {
            System.out.println("Opération annulée. La priorité demeure inchangée (" + tache.getPriorite() + ").");
            return false;
        }

        boolean succes = gestionnaire.modifierPriorite(id, nouvellePriorite);
        if (succes) {
            System.out.println("Succès : La priorité de la tâche #" + id + " a été modifiée à " + nouvellePriorite + ".");
            return true;
        }
        return false;
    }

    /**
     * Permet à l'utilisateur d'attribuer ou de modifier l'échéance d'une tâche existante de manière interactive (US-06).
     * La date doit respecter le format strict AAAA-MM-JJ (les dates passées sont acceptées).
     * En cas de format invalide ou d'annulation, l'échéance préexistante reste strictement inchangée.
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si l'échéance a été mise à jour avec succès, false sinon.
     */
    public boolean modifierEcheanceInteractive(GestionnaireTaches gestionnaire) {
        System.out.print("Entrez l'identifiant de la tâche pour attribuer/modifier son échéance (ou \"annuler\") : ");
        String saisieId = scanner.nextLine();

        if (estAnnulation(saisieId)) {
            System.out.println("Opération annulée.");
            return false;
        }

        int id;
        try {
            id = Integer.parseInt(saisieId.trim());
        } catch (NumberFormatException e) {
            System.out.println("Erreur : L'identifiant doit être un entier numérique valide.");
            return false;
        }

        Tache tache = gestionnaire.trouverTacheParId(id);
        if (tache == null) {
            System.out.println("Erreur : Aucune tâche trouvée avec l'identifiant #" + id + ".");
            return false;
        }

        String echeanceActuelle = (tache.getEcheance() != null) ? tache.getEcheance().toString() : "aucune";
        System.out.println("Tâche sélectionnée : #" + id + " (\"" + tache.getTitre() + "\") - Échéance actuelle : " + echeanceActuelle);

        LocalDate nouvelleEcheance;
        while (true) {
            System.out.print("Nouvelle échéance (AAAA-MM-JJ ou \"annuler\") : ");
            String saisieDate = scanner.nextLine();

            if (estAnnulation(saisieDate)) {
                System.out.println("Opération annulée. L'échéance demeure inchangée (" + echeanceActuelle + ").");
                return false;
            }

            if (saisieDate.trim().isEmpty()) {
                System.out.println("Erreur : Veuillez saisir une date au format AAAA-MM-JJ (ex. 2026-11-15) ou taper \"annuler\".");
                continue;
            }

            try {
                nouvelleEcheance = LocalDate.parse(saisieDate.trim(), FORMAT_DATE);
                break;
            } catch (DateTimeParseException e) {
                System.out.println("Erreur : Date invalide. Utilisez le format AAAA-MM-JJ (ex. 2026-11-15).");
            }
        }

        boolean succes = gestionnaire.modifierEcheance(id, nouvelleEcheance);
        if (succes) {
            System.out.println("Succès : L'échéance de la tâche #" + id + " a été mise à jour au " + nouvelleEcheance + ".");
            return true;
        }
        return false;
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

    /**
     * Affiche l'ensemble des tâches sous forme d'un tableau structuré et lisible en console.
     *
     * @param gestionnaire le gestionnaire contenant les tâches à afficher.
     */
    public void afficherTaches(GestionnaireTaches gestionnaire) {
        List<Tache> taches = gestionnaire.getTaches();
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
}
