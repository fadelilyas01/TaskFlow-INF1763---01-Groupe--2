package ca.inf1763.taskflow;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gère les interactions et saisies utilisateur en ligne de commande.
 */
public class SaisieUtilisateur {

    private static final Logger LOG = LoggerFactory.getLogger(SaisieUtilisateur.class);
    private static final String MOT_ANNULATION = "annuler";
    private static final DateTimeFormatter FORMAT_DATE = TaskCsvSerializer.FORMAT_DATE;
    private final Scanner scanner;
    private final VueConsole vue;

    /**
     * Représente le résultat d'une saisie de date d'échéance optionnelle (US-03).
     */
    public record ResultatSaisieDate(boolean estAnnule, LocalDate date) {
        public static ResultatSaisieDate annuler() {
            return new ResultatSaisieDate(true, null);
        }

        public static ResultatSaisieDate avecDate(LocalDate date) {
            return new ResultatSaisieDate(false, date);
        }
    }

    public SaisieUtilisateur() {
        this(new Scanner(System.in));
    }

    public SaisieUtilisateur(Scanner scanner) {
        this(scanner, new VueConsole());
    }

    public SaisieUtilisateur(Scanner scanner, VueConsole vue) {
        this.scanner = scanner;
        this.vue = vue;
    }

    /**
     * Lit une ligne sur le flux d'entrée en gérant proprement la fin de flux (EOF).
     *
     * @return la ligne lue, ou null si le flux d'entrée est fermé.
     */
    private String lireLigne() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine();
    }

    /**
     * Vérifie si la chaîne saisie correspond au mot-clé d'annulation.
     */
    public boolean estAnnulation(String saisie) {
        return saisie != null && saisie.trim().equalsIgnoreCase(MOT_ANNULATION);
    }

    /**
     * Parse une chaîne de caractères en date LocalDate selon le format strict de l'application.
     *
     * @param saisieTexte la chaîne représentant la date.
     * @return la date parsée.
     * @throws DateTimeParseException si le format ou les valeurs de date sont invalides.
     */
    public LocalDate parserDate(String saisieTexte) throws DateTimeParseException {
        return LocalDate.parse(saisieTexte.trim(), FORMAT_DATE);
    }

    /**
     * Demande et valide un titre de tâche en console (US-01).
     * Redemande tant que le titre est vide ou composé uniquement d'espaces.
     *
     * @return le titre saisi, ou null si l'utilisateur a saisi "annuler".
     */
    public String demanderTitreValide() {
        while (true) {
            vue.afficherInviteTitre();
            String saisie = lireLigne();
            if (saisie == null || estAnnulation(saisie)) {
                return null;
            }

            if (saisie.trim().isEmpty()) {
                vue.afficherErreurTitreVide();
                LOG.warn("Titre vide refusé");
                continue;
            }

            return saisie.trim();
        }
    }

    /**
     * Raccourci vers {@link #demanderTitreValide()} pour préserver la compatibilité.
     */
    public String demanderTitre() {
        return demanderTitreValide();
    }

    /**
     * Demande et valide la priorité de la tâche en console (US-02).
     * Accepte 1/Basse, 2/Normale, 3/Élevée (insensible à la casse).
     * Une entrée vide (Entrée seule) sélectionne la priorité NORMALE par défaut.
     *
     * @return la priorité choisie, ou null si l'utilisateur a annulé.
     */
    public Tache.Priorite demanderPrioriteValide() {
        while (true) {
            vue.afficherInvitePriorite();
            String saisie = lireLigne();
            if (saisie == null || estAnnulation(saisie)) {
                return null;
            }

            if (saisie.trim().isEmpty()) {
                return Tache.Priorite.NORMALE;
            }

            try {
                return Tache.Priorite.fromString(saisie.trim());
            } catch (IllegalArgumentException e) {
                vue.afficherErreurPriorite();
                LOG.warn("Priorité invalide refusée");
            }
        }
    }

    /**
     * Raccourci vers {@link #demanderPrioriteValide()} pour préserver la compatibilité.
     */
    public Tache.Priorite demanderPriorite() {
        return demanderPrioriteValide();
    }

    /**
     * Demande une date d'échéance optionnelle lors de la création d'une tâche (US-03).
     * Une entrée vide correspond à l'absence d'échéance.
     *
     * @return le résultat de saisie indiquant l'annulation ou la date choisie.
     */
    public ResultatSaisieDate demanderDateOptionnelle() {
        while (true) {
            vue.afficherInviteEcheance();
            String saisie = lireLigne();
            if (saisie == null || estAnnulation(saisie)) {
                return ResultatSaisieDate.annuler();
            }

            if (saisie.trim().isEmpty()) {
                return ResultatSaisieDate.avecDate(null);
            }

            try {
                return ResultatSaisieDate.avecDate(parserDate(saisie));
            } catch (DateTimeParseException e) {
                vue.afficherErreurDate();
                LOG.warn("Date d'échéance invalide refusée");
            }
        }
    }

    /**
     * Demande une date d'échéance valide et obligatoire (US-06).
     * Refuse les entrées vides et redemande jusqu'à obtention d'une date valide ou annulation.
     *
     * @return la nouvelle date saisie, ou null en cas d'annulation.
     */
    public LocalDate demanderDateValide() {
        while (true) {
            vue.afficherInviteNouvelleEcheance();
            String saisieDate = lireLigne();
            if (saisieDate == null || estAnnulation(saisieDate)) {
                return null;
            }

            if (saisieDate.trim().isEmpty()) {
                vue.afficherErreurDateVide();
                LOG.warn("Date d'échéance vide refusée");
                continue;
            }

            try {
                return parserDate(saisieDate);
            } catch (DateTimeParseException e) {
                vue.afficherErreurDate();
                LOG.warn("Date d'échéance invalide refusée");
            }
        }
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
        String titre = demanderTitreValide();
        if (titre == null) {
            vue.afficherAjoutAnnule();
            return null;
        }

        Tache tache = gestionnaire.ajouterTache(titre);
        vue.afficherTacheAjoutee(tache.getId());
        LOG.info("Tâche {} ajoutée", tache.getId());
        return tache;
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
        String titre = demanderTitreValide();
        if (titre == null) {
            vue.afficherAjoutAnnule();
            return null;
        }

        Tache.Priorite priorite = demanderPrioriteValide();
        if (priorite == null) {
            vue.afficherAjoutAnnule();
            return null;
        }

        Tache tache = gestionnaire.ajouterTache(titre, priorite);
        vue.afficherTacheAjoutee(tache.getId(), tache.getPriorite());
        LOG.info("Tâche {} ajoutée avec la priorité {}", tache.getId(), tache.getPriorite());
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
        LOG.info("Tâche {} ajoutée", tache.getId());
        return tache;
    }

    /**
     * Demande et valide l'identifiant d'une tâche existante de manière interactive (Refactoring R6 : Unify Validation).
     * Centralise la gestion de l'annulation, le contrôle du format numérique et la recherche de la tâche.
     *
     * @param gestionnaire  le gestionnaire de tâches.
     * @param messagePrompt le message affiché à l'utilisateur pour demander l'identifiant.
     * @return la tâche trouvée, ou null en cas d'annulation, de format invalide ou d'identifiant introuvable.
     */
    public Tache demanderEtValiderTacheExistante(GestionnaireTaches gestionnaire, String messagePrompt) {
        vue.afficherInvite(messagePrompt);
        String saisie = lireLigne();
        if (saisie == null || estAnnulation(saisie)) {
            vue.afficherOperationAnnulee();
            return null;
        }

        int id;
        try {
            id = Integer.parseInt(saisie.trim());
        } catch (NumberFormatException e) {
            vue.afficherErreurIdentifiantNonNumerique();
            return null;
        }

        Tache tache = gestionnaire.trouverTacheParId(id);
        if (tache == null) {
            vue.afficherErreurTacheIntrouvable(id);
            LOG.warn("Identifiant inconnu : {}", id);
            return null;
        }

        return tache;
    }

    /**
     * Traite l'affichage et le statut de retour suite au marquage d'une tâche comme terminée.
     */
    private boolean traiterResultatMarquage(GestionnaireTaches.ResultatMarquageTerminee resultat, int id, String titre) {
        switch (resultat) {
            case SUCCES:
                vue.afficherTacheTerminee(id, titre);
                LOG.info("Tâche {} marquée comme terminée", id);
                return true;
            case DEJA_TERMINEE:
                vue.afficherTacheDejaTerminee(id, titre);
                LOG.warn("Tâche {} déjà terminée", id);
                return true;
            case INTROUVABLE:
            default:
                vue.afficherErreurTacheIntrouvable(id);
                LOG.warn("Identifiant inconnu : {}", id);
                return false;
        }
    }

    /**
     * Permet à l'utilisateur de marquer une tâche comme terminée de manière interactive (US-04).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si le statut a été mis à jour ou si elle était déjà terminée, false en cas d'erreur ou d'annulation.
     */
    public boolean marquerTermineeInteractive(GestionnaireTaches gestionnaire) {
        Tache tache = demanderEtValiderTacheExistante(gestionnaire,
                "Entrez l'identifiant de la tâche à marquer comme terminée (ou \"annuler\") : ");
        if (tache == null) {
            return false;
        }

        return traiterResultatMarquage(gestionnaire.marquerTerminee(tache.getId()), tache.getId(), tache.getTitre());
    }

    /**
     * Permet à l'utilisateur de retirer l'échéance d'une tâche de manière interactive (US-07).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si l'échéance a été retirée avec succès, false sinon.
     */
    public boolean retirerEcheanceInteractive(GestionnaireTaches gestionnaire) {
        Tache tache = demanderEtValiderTacheExistante(gestionnaire,
                "Entrez l'identifiant de la tâche pour retirer son échéance (ou \"annuler\") : ");
        if (tache == null) {
            return false;
        }

        int id = tache.getId();
        if (tache.getEcheance() == null) {
            vue.afficherAucuneEcheance(id);
            return true;
        }

        boolean succes = gestionnaire.retirerEcheance(id);
        if (succes) {
            vue.afficherEcheanceRetiree(id, tache.getTitre());
            LOG.info("Échéance de la tâche {} retirée", id);
            return true;
        }
        return false;
    }

    /**
     * Permet à l'utilisateur de modifier la priorité d'une tâche existante de manière interactive (US-05).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si la priorité a été modifiée avec succès, false sinon.
     */
    public boolean modifierPrioriteInteractive(GestionnaireTaches gestionnaire) {
        Tache tache = demanderEtValiderTacheExistante(gestionnaire,
                "Entrez l'identifiant de la tâche pour modifier sa priorité (ou \"annuler\") : ");
        if (tache == null) {
            return false;
        }

        int id = tache.getId();
        vue.afficherSelectionPriorite(id, tache.getTitre(), tache.getPriorite());
        Tache.Priorite nouvellePriorite = demanderPrioriteValide();
        if (nouvellePriorite == null) {
            vue.afficherPrioriteInchangee(tache.getPriorite());
            return false;
        }

        boolean succes = gestionnaire.modifierPriorite(id, nouvellePriorite);
        if (succes) {
            vue.afficherPrioriteModifiee(id, nouvellePriorite);
            LOG.info("Priorité de la tâche {} modifiée à {}", id, nouvellePriorite);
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
        Tache tache = demanderEtValiderTacheExistante(gestionnaire,
                "Entrez l'identifiant de la tâche pour attribuer/modifier son échéance (ou \"annuler\") : ");
        if (tache == null) {
            return false;
        }

        int id = tache.getId();
        String echeanceActuelle = (tache.getEcheance() != null) ? tache.getEcheance().toString() : "aucune";
        vue.afficherSelectionEcheance(id, tache.getTitre(), echeanceActuelle);

        LocalDate nouvelleEcheance = demanderDateValide();
        if (nouvelleEcheance == null) {
            vue.afficherEcheanceInchangee(echeanceActuelle);
            return false;
        }

        boolean succes = gestionnaire.modifierEcheance(id, nouvelleEcheance);
        if (succes) {
            vue.afficherEcheanceModifiee(id, nouvelleEcheance);
            LOG.info("Échéance de la tâche {} mise à jour", id);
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
            vue.afficherSauvegardeReussie(nbTaches, gestionnaireFichier.getCheminFichier());
            LOG.info("Sauvegarde réussie : {} tâche(s)", nbTaches);
            return true;
        } catch (java.io.FileNotFoundException e) {
            // Couvre les cas de permissions restreintes ou de chemin inaccessible/inexistant (US-12).
            vue.afficherEchecEcriture(gestionnaireFichier.getCheminFichier(), e.getMessage());
            journaliserEchecSauvegarde(e);
            return false;
        } catch (java.io.IOException e) {
            // Toute autre erreur d'entrée/sortie survenue pendant l'écriture (US-12).
            vue.afficherErreurEntreeSortie(e.getMessage());
            journaliserEchecSauvegarde(e);
            return false;
        }
    }

    private void journaliserEchecSauvegarde(java.io.IOException erreur) {
        journaliserErreurEntreeSortie("Échec de la sauvegarde", erreur);
    }

    private void journaliserErreurEntreeSortie(String message, java.io.IOException erreur) {
        // Le message d'une exception d'E/S peut contenir un chemin personnel.
        java.io.IOException erreurSansDonnees = new java.io.IOException(erreur.getClass().getName());
        erreurSansDonnees.setStackTrace(erreur.getStackTrace());
        LOG.error(message, erreurSansDonnees);
    }

    /**
     * Permet à l'utilisateur d'exporter la liste des tâches au format Excel (.xlsx) (US-13 & US-14).
     *
     * @param gestionnaire le gestionnaire de tâches.
     * @return true si l'exportation a réussi, false sinon.
     */
    public boolean exporterExcelInteractive(GestionnaireTaches gestionnaire) {
        return exporterExcelInteractive(gestionnaire, ExporteurExcel.resoudreCheminParDefaut(System.getenv()));
    }

    public boolean exporterExcelInteractive(GestionnaireTaches gestionnaire, String cheminParDefaut) {
        vue.afficherInviteCheminExcel(cheminParDefaut);
        String ligne = lireLigne();
        if (ligne == null || estAnnulation(ligne)) {
            vue.afficherOperationAnnulee();
            return false;
        }
        String saisie = ligne.trim();

        String cheminFichier = saisie.isEmpty() ? cheminParDefaut : saisie;
        java.util.List<Tache> taches = gestionnaire.getTaches();

        try {
            new ExporteurExcel().exporter(taches, cheminFichier);
            vue.afficherExportExcelReussi(taches.size(), cheminFichier);
            LOG.info("Export Excel réussi : {} tâche(s) exportée(s)", taches.size());
            return true;
        } catch (java.io.IOException e) {
            vue.afficherErreurExportExcel(cheminFichier, e.getMessage());
            journaliserErreurEntreeSortie("Échec de l'exportation Excel", e);
            return false;
        }
    }
}
