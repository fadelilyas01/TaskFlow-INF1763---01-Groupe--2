import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

/**
 * Gère la saisie et la validation des entrées utilisateur au clavier pour
 * l'ajout de tâches (US-1 et US-3).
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
     * Exception interne signalant que l'utilisateur a tapé "annuler" pendant
     * la saisie d'une échéance.
     */
    private static class SaisieAnnuleeException extends RuntimeException {
    }

    /**
     * Déroule l'intégralité du flux d'ajout d'une tâche : demande du titre,
     * puis de l'échéance, création de la tâche et message de confirmation.
     *
     * @param gestionnaire le gestionnaire auquel ajouter la tâche.
     * @return la tâche créée, ou {@code null} si l'utilisateur a annulé.
     */
    public Tache ajouterTacheInteractive(GestionnaireTaches gestionnaire) {
        String titre = demanderTitre();
        if (titre == null) {
            System.out.println("Ajout annulé. Aucune tâche n'a été ajoutée.");
            return null;
        }

        LocalDate echeance;
        try {
            echeance = demanderEcheance();
        } catch (SaisieAnnuleeException e) {
            System.out.println("Ajout annulé. Aucune tâche n'a été ajoutée.");
            return null;
        }

        Tache tache = gestionnaire.ajouterTache(titre, echeance);
        System.out.println("Tâche ajoutée avec l'identifiant " + tache.getId() + ".");
        return tache;
    }

    /**
     * Demande un titre de tâche (US-1). Redemande tant que le titre est vide
     * ou composé uniquement d'espaces ; l'utilisateur peut taper "annuler"
     * pour abandonner l'ajout.
     *
     * @return le titre saisi (débarrassé des espaces superflus), ou
     *         {@code null} si l'utilisateur a annulé.
     */
    public String demanderTitre() {
        while (true) {
            System.out.print("Titre de la tâche (ou \"annuler\" pour abandonner) : ");
            String saisie = scanner.nextLine();

            if (estAnnulation(saisie)) {
                return null;
            }
            if (saisie.trim().isEmpty()) {
                System.out.println("Le titre ne peut pas être vide. Veuillez réessayer.");
                continue;
            }
            return saisie.trim();
        }
    }

    /**
     * Demande une échéance optionnelle au format AAAA-MM-JJ (US-3). Une
     * entrée vide (Entrée seule) signifie qu'aucune échéance n'est définie.
     * Les dates invalides (mauvais format ou date impossible) sont refusées
     * et redemandées ; l'utilisateur peut taper "annuler" pour abandonner
     * l'ajout de la tâche.
     *
     * @return l'échéance saisie, ou {@code null} si aucune échéance n'a été
     *         fournie.
     * @throws SaisieAnnuleeException si l'utilisateur annule la saisie.
     */
    public LocalDate demanderEcheance() {
        while (true) {
            System.out.print("Échéance (AAAA-MM-JJ, Entrée pour aucune, ou \"annuler\") : ");
            String saisie = scanner.nextLine();

            if (saisie.trim().isEmpty()) {
                return null;
            }
            if (estAnnulation(saisie)) {
                throw new SaisieAnnuleeException();
            }
            try {
                return LocalDate.parse(saisie.trim(), FORMAT_DATE);
            } catch (DateTimeParseException e) {
                System.out.println("Date invalide. Utilisez le format AAAA-MM-JJ (ex. 2026-11-15).");
            }
        }
    }

    private boolean estAnnulation(String saisie) {
        return saisie != null && saisie.trim().equalsIgnoreCase(MOT_ANNULATION);
    }
}
