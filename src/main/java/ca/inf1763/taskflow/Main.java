package ca.inf1763.taskflow;

import java.io.IOException;
import java.util.Scanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Point d'entrée principal de l'application TaskFlow.
 */
public class Main {

    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    private static final String OPTION_AJOUTER_TITRE = "1";
    private static final String OPTION_AJOUTER_PRIORITE = "2";
    private static final String OPTION_AJOUTER_ECHEANCE = "3";
    private static final String OPTION_AFFICHER = "4";
    private static final String OPTION_MARQUER_TERMINEE = "5";
    private static final String OPTION_MODIFIER_PRIORITE = "6";
    private static final String OPTION_MODIFIER_ECHEANCE = "7";
    private static final String OPTION_RETIRER_ECHEANCE = "8";
    private static final String OPTION_SAUVEGARDER = "9";
    private static final String OPTION_QUITTER = "0";

    public static void main(String[] args) {
        LOG.info("Démarrage de TaskFlow");
        try {
            executer();
        } finally {
            LOG.info("Arrêt de TaskFlow");
        }
    }

    private static void executer() {
        Scanner scanner = new Scanner(System.in);
        GestionnaireFichier gestionnaireFichier = new GestionnaireFichier();
        GestionnaireTaches gestionnaireTaches = new GestionnaireTaches();
        SaisieUtilisateur saisieUtilisateur = new SaisieUtilisateur(scanner);

        // US-11 & US-09 : Rechargement des données et vérification de conformité
        try {
            int nbTaches = gestionnaireTaches.chargerAutomatiquement(gestionnaireFichier);
            LOG.info("{} tâche(s) rechargée(s)", nbTaches);
            if (nbTaches > 0) {
                System.out.println("Données rechargées avec succès : " + nbTaches + " tâche(s) présente(s).");
                afficherResumeTaches(gestionnaireTaches, nbTaches);
            } else {
                System.out.println("Aucune donnée préexistante : démarrage avec une liste de tâches vide.");
            }
        } catch (FichierCorrompuException e) {
            LOG.error("Fichier de données corrompu ou mal formé");
            System.err.println("ERREUR CRITIQUE [US-11] : Le fichier de données est corrompu ou mal formé.");
            System.err.println("Cause : " + e.getMessage());
            System.err.println("Interruption immédiate du démarrage pour préserver l'intégrité de vos données.");
            return;
        } catch (IOException e) {
            LOG.error("Erreur d'accès au fichier de données");
            System.err.println("Erreur d'accès au fichier de données : " + e.getMessage());
            return;
        }

        System.out.println("=== TaskFlow démarré avec succès ===");

        boolean continuer = true;

        while (continuer) {
            afficherMenu();
            System.out.print("Choisissez une option (0-9) : ");
            String choix = scanner.nextLine().trim();

            switch (choix) {
                case OPTION_AJOUTER_TITRE:
                    saisieUtilisateur.ajouterTacheTitreInteractive(gestionnaireTaches);
                    break;
                case OPTION_AJOUTER_PRIORITE:
                    saisieUtilisateur.ajouterTachePrioriteInteractive(gestionnaireTaches);
                    break;
                case OPTION_AJOUTER_ECHEANCE:
                    saisieUtilisateur.ajouterTacheEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_AFFICHER:
                    saisieUtilisateur.afficherTaches(gestionnaireTaches);
                    break;
                case OPTION_MARQUER_TERMINEE:
                    saisieUtilisateur.marquerTermineeInteractive(gestionnaireTaches);
                    break;
                case OPTION_MODIFIER_PRIORITE:
                    saisieUtilisateur.modifierPrioriteInteractive(gestionnaireTaches);
                    break;
                case OPTION_MODIFIER_ECHEANCE:
                    saisieUtilisateur.modifierEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_RETIRER_ECHEANCE:
                    saisieUtilisateur.retirerEcheanceInteractive(gestionnaireTaches);
                    break;
                case OPTION_SAUVEGARDER:
                    saisieUtilisateur.sauvegarderInteractive(gestionnaireTaches, gestionnaireFichier);
                    break;
                case OPTION_QUITTER:
                    System.out.println("\nMerci d'avoir utilisé TaskFlow. Au revoir !");
                    continuer = false;
                    break;
                default:
                    System.out.println("Option invalide. Veuillez saisir un chiffre entre 0 et 9.");
                    LOG.warn("Option de menu invalide refusée");
            }
        }
    }

    private static void afficherMenu() {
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
