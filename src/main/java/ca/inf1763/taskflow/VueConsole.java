package ca.inf1763.taskflow;

import java.time.LocalDate;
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
    public void afficherResumeTaches(List<Tache> taches, int nombreTotalTaches) {
        int nombreTachesAFaire = 0;
        int nombreTachesEnCours = 0;
        int nombreTachesTerminees = 0;

        for (Tache tacheCourante : taches) {
            switch (tacheCourante.getStatut()) {
                case A_FAIRE:
                    nombreTachesAFaire++;
                    break;
                case EN_COURS:
                    nombreTachesEnCours++;
                    break;
                case TERMINEE:
                    nombreTachesTerminees++;
                    break;
            }
        }

        System.out.println("=== Résumé des tâches rechargées ===");
        System.out.println("À faire   : " + nombreTachesAFaire);
        System.out.println("En cours  : " + nombreTachesEnCours);
        System.out.println("Terminées : " + nombreTachesTerminees);
        System.out.println("Total     : " + nombreTotalTaches);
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

    public void afficherAjoutAnnule() {
        System.out.println("Opération annulée. Aucune tâche n'a été ajoutée.");
    }

    public void afficherOperationAnnulee() {
        System.out.println("Opération annulée.");
    }

    public void afficherTacheAjoutee(int id, Tache.Priorite priorite) {
        System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + id + " (priorité : " + priorite + ").");
    }

    public void afficherTacheAjoutee(int id) {
        System.out.println("Succès : Tâche ajoutée avec l'identifiant #" + id + ".");
    }

    public void afficherTacheTerminee(int id, String titre) {
        System.out.println("Succès : La tâche #" + id + " (\"" + titre + "\") a été marquée comme terminée.");
    }

    public void afficherTacheDejaTerminee(int id, String titre) {
        System.out.println("Information : La tâche #" + id + " (\"" + titre + "\") est déjà marquée comme terminée.");
    }

    public void afficherAucuneEcheance(int id) {
        System.out.println("Information : La tâche #" + id + " n'avait déjà aucune échéance.");
    }

    public void afficherEcheanceRetiree(int id, String titre) {
        System.out.println("Succès : L'échéance de la tâche #" + id + " (\"" + titre + "\") a été retirée avec succès.");
    }

    public void afficherSelectionPriorite(int id, String titre, Tache.Priorite priorite) {
        System.out.println("Tâche sélectionnée : #" + id + " (\"" + titre + "\") - Priorité actuelle : " + priorite);
    }

    public void afficherPrioriteInchangee(Tache.Priorite priorite) {
        System.out.println("Opération annulée. La priorité demeure inchangée (" + priorite + ").");
    }

    public void afficherPrioriteModifiee(int id, Tache.Priorite nouvellePriorite) {
        System.out.println("Succès : La priorité de la tâche #" + id + " a été modifiée à " + nouvellePriorite + ".");
    }

    public void afficherSelectionEcheance(int id, String titre, String echeanceActuelle) {
        System.out.println("Tâche sélectionnée : #" + id + " (\"" + titre + "\") - Échéance actuelle : " + echeanceActuelle);
    }

    public void afficherEcheanceInchangee(String echeanceActuelle) {
        System.out.println("Opération annulée. L'échéance demeure inchangée (" + echeanceActuelle + ").");
    }

    public void afficherEcheanceModifiee(int id, LocalDate nouvelleEcheance) {
        System.out.println("Succès : L'échéance de la tâche #" + id + " a été mise à jour au " + nouvelleEcheance + ".");
    }

    public void afficherSauvegardeReussie(int nbTaches, String chemin) {
        System.out.println("Sauvegarde réussie : " + nbTaches + " tâche(s) enregistrée(s) avec succès dans "
            + chemin + ".");
    }

    public void afficherEchecEcriture(String chemin, String detail) {
        System.out.println("Échec de la sauvegarde : impossible d'écrire dans \""
            + chemin
            + "\" (permissions restreintes ou chemin invalide). Aucune tâche n'a été enregistrée.");
        System.out.println("Détail : " + detail);
    }

    public void afficherErreurEntreeSortie(String detail) {
        System.out.println("Échec de la sauvegarde : une erreur d'entrée/sortie est survenue. "
            + "Aucune tâche n'a été enregistrée.");
        System.out.println("Détail : " + detail);
    }

    public void afficherInviteCheminExcel(String cheminParDefaut) {
        System.out.print("Entrez le chemin du fichier Excel (Entrée pour \"" + cheminParDefaut + "\", ou \"annuler\") : ");
    }

    public void afficherExportExcelReussi(int nbTaches, String cheminFichier) {
        System.out.println("Exportation réussie : " + nbTaches + " tâche(s) exportée(s) dans le fichier " + cheminFichier + ".");
    }

    public void afficherErreurExportExcel(String cheminFichier, String detail) {
        System.err.println("Échec de l'exportation Excel : impossible d'écrire dans le fichier \"" + cheminFichier + "\".");
        if (detail != null && !detail.isEmpty()) {
            System.err.println("Détail : " + detail);
        }
    }

    /**
     * Affiche le résumé des tâches et les détails de l'envoi simulé au service de rapports (US-15).
     * La clé secrète reçue doit déjà être masquée.
     *
     * @param resultat résultat de la simulation de rapport
     */
    public void afficherRapportSimule(ServiceRapports.ResultatRapportSimule resultat) {
        ServiceRapports.ResumeTaches resume = resultat.resume();
        System.out.println("\n=== Résumé des tâches — Envoi simulé au service de rapports ===");
        System.out.println("À faire    : " + resume.aFaire());
        System.out.println("En cours   : " + resume.enCours());
        System.out.println("Terminées  : " + resume.terminees());
        System.out.println("En retard  : " + resume.enRetard());
        System.out.println("Total      : " + resume.total());
        System.out.println("---------------------------------------------------------------");
        System.out.println("Service    : " + resultat.urlService());
        System.out.println("Clé accès  : " + resultat.cleMasquee());
        System.out.println("Statut     : Envoi simulé avec succès (aucun appel réseau effectué).");
    }

    public void afficherErreurRapport(String message) {
        System.err.println("Erreur [US-15] : " + message);
    }
}
